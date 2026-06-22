package com.delivery.orderservice.facade;

import com.delivery.orderservice.adapter.PaymentGateway;
import com.delivery.orderservice.adapter.PaymentResult;
import com.delivery.orderservice.adapter.PricingGateway;
import com.delivery.orderservice.adapter.PricingResult;
import com.delivery.orderservice.chain.OrderValidator;
import com.delivery.orderservice.decorator.BaseOrderItem;
import com.delivery.orderservice.decorator.DecoratorRegistry;
import com.delivery.orderservice.decorator.OrderItemComponent;
import com.delivery.orderservice.dto.OrderItemRequest;
import com.delivery.orderservice.dto.OrderRequest;
import com.delivery.orderservice.factory.OrderFactoryRegistry;
import com.delivery.orderservice.model.Order;
import com.delivery.orderservice.model.OrderItem;
import com.delivery.orderservice.model.OrderStatus;
import com.delivery.orderservice.observer.OrderEvent;
import com.delivery.orderservice.observer.OrderEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * PADRÃO FACADE
 *
 * Simplifica as operações de pedido orquestrando todos os subsistemas:
 *
 * criarPedido:
 *   1. Chain of Responsibility → validação
 *   2. Factory → criação do pedido
 *   3. Decorator → aplicação de extras nos itens
 *   4. Observer → publicação de evento
 *
 * pagarPedido:
 *   1. Adapter → processamento do pagamento via payment-service
 *   2. Observer → publicação de evento
 */
@Service
public class OrderFacade {

    private static final Logger log = LoggerFactory.getLogger(OrderFacade.class);

    private final OrderValidator validationChain;
    private final OrderFactoryRegistry factoryRegistry;
    private final DecoratorRegistry decoratorRegistry;
    private final PaymentGateway paymentGateway;
    private final PricingGateway pricingGateway;
    private final OrderEventPublisher eventPublisher;

    public OrderFacade(
            OrderValidator validationChain,
            OrderFactoryRegistry factoryRegistry,
            DecoratorRegistry decoratorRegistry,
            PaymentGateway paymentGateway,
            PricingGateway pricingGateway,
            OrderEventPublisher eventPublisher) {
        this.validationChain = validationChain;
        this.factoryRegistry = factoryRegistry;
        this.decoratorRegistry = decoratorRegistry;
        this.paymentGateway = paymentGateway;
        this.pricingGateway = pricingGateway;
        this.eventPublisher = eventPublisher;
    }

    public Order criarPedido(OrderRequest request) {
        log.info("=== INICIANDO CRIAÇÃO DE PEDIDO ===");

        // 1. CHAIN OF RESPONSIBILITY - Validação
        log.info("Etapa 1: Validação (Chain of Responsibility)");
        validationChain.validar(request);

        // 2. FACTORY - Criação do pedido
        log.info("Etapa 2: Criação do Pedido (Factory)");
        Order order = factoryRegistry.criarPedido(request.getTipo());
        order.setClienteNome(request.getClienteNome());
        order.setEndereco(request.getEndereco());

        // 3. DECORATOR - Aplicação de extras nos itens
        log.info("Etapa 3: Processamento de Itens (Decorator)");
        List<OrderItem> itensProcessados = processarItens(request.getItens());
        order.setItens(itensProcessados);
        order.calcularTotal();

        if (request.getCupom() != null && !request.getCupom().isBlank()) {
            order.setCupom(request.getCupom());
            log.info("Etapa 3.1: Ajuste de preço via pricing-service para o cupom {}", request.getCupom());
            PricingResult pricingResult = pricingGateway.calcularPreco(
                    order.getId(),
                    order.getTotal(),
                    request.getCupom());

            if (pricingResult != null && pricingResult.isAprovado()) {
                order.setTotal(pricingResult.getValorFinal());
                log.info("Valor ajustado para pedido {}: {}", order.getId(), pricingResult.getValorFinal());
            } else {
                log.warn("Cupom {} não pôde ser aplicado para o pedido {}", request.getCupom(), order.getId());
            }
        }

        // 4. OBSERVER - Publicação de evento
        log.info("Etapa 4: Publicação de Evento (Observer)");
        eventPublisher.publicar(order, OrderEvent.TipoEvento.PEDIDO_CRIADO);

        log.info("=== PEDIDO {} CRIADO COM SUCESSO - AGUARDANDO PAGAMENTO ===", order.getId());
        return order;
    }

    public Order pagarPedido(Order order, String formaPagamento) {
        log.info("=== INICIANDO PAGAMENTO DO PEDIDO {} ===", order.getId());

        order.setFormaPagamento(formaPagamento);

        // 1. ADAPTER - Processamento do pagamento via payment-service
        log.info("Etapa 1: Pagamento (Adapter → payment-service)");
        PaymentResult paymentResult = paymentGateway.processarPagamento(
                order.getId(), order.getTotal(), formaPagamento);

        if (!paymentResult.isAprovado()) {
            order.setStatus(OrderStatus.CANCELADO);
            eventPublisher.publicar(order, OrderEvent.TipoEvento.PEDIDO_CANCELADO);
            throw new RuntimeException("Pagamento recusado: " + paymentResult.getMensagem());
        }

        order.setStatus(OrderStatus.PAGO);

        // 2. OBSERVER - Publicação de evento
        log.info("Etapa 2: Publicação de Evento (Observer)");
        eventPublisher.publicar(order, OrderEvent.TipoEvento.PEDIDO_ATUALIZADO);

        log.info("=== PEDIDO {} PAGO COM SUCESSO ===", order.getId());
        return order;
    }

    private List<OrderItem> processarItens(List<OrderItemRequest> itensRequest) {
        List<OrderItem> itens = new ArrayList<>();

        for (OrderItemRequest itemReq : itensRequest) {
            OrderItemComponent component = new BaseOrderItem(
                    itemReq.getNome(), itemReq.getPrecoUnitario());

            component = decoratorRegistry.aplicarExtras(component, itemReq.getExtras());

            OrderItem item = new OrderItem(
                    component.getDescricao(),
                    itemReq.getQuantidade(),
                    component.getPreco());

            if (itemReq.getExtras() != null) {
                item.setExtras(itemReq.getExtras());
            }

            itens.add(item);
        }

        return itens;
    }
}
