package com.delivery.orderservice.facade;

import com.delivery.orderservice.adapter.PaymentGateway;
import com.delivery.orderservice.adapter.PaymentResult;
import com.delivery.orderservice.adapter.PricingGateway;
import com.delivery.orderservice.adapter.PricingResult;
import com.delivery.orderservice.chain.EnderecoValidator;
import com.delivery.orderservice.chain.ItensValidator;
import com.delivery.orderservice.chain.OrderValidator;
import com.delivery.orderservice.decorator.DecoratorRegistry;
import com.delivery.orderservice.dto.OrderItemRequest;
import com.delivery.orderservice.dto.OrderRequest;
import com.delivery.orderservice.factory.DeliveryOrderFactory;
import com.delivery.orderservice.factory.OrderFactoryRegistry;
import com.delivery.orderservice.factory.RetiradaOrderFactory;
import com.delivery.orderservice.model.Order;
import com.delivery.orderservice.model.OrderStatus;
import com.delivery.orderservice.model.OrderType;
import com.delivery.orderservice.observer.OrderEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Facade - Orquestração completa do pedido")
class OrderFacadeTest {

    private OrderFacade facade;
    private PaymentGateway paymentGateway;
    private PricingGateway pricingGateway;

    @BeforeEach
    void setUp() {
        ItensValidator itens = new ItensValidator();
        EnderecoValidator endereco = new EnderecoValidator();
        itens.setNext(endereco);
        OrderValidator chain = itens;

        OrderFactoryRegistry factory = new OrderFactoryRegistry(
                List.of(new DeliveryOrderFactory(), new RetiradaOrderFactory()));

        DecoratorRegistry decorator = new DecoratorRegistry();

        paymentGateway = mock(PaymentGateway.class);
        pricingGateway = mock(PricingGateway.class);

        when(paymentGateway.processarPagamento(anyString(), any(BigDecimal.class), anyString()))
                .thenReturn(new PaymentResult(true, "TEST-PAY", "Pagamento aprovado (mock de teste)"));

        ApplicationEventPublisher mockPublisher = mock(ApplicationEventPublisher.class);
        OrderEventPublisher eventPublisher = new OrderEventPublisher(mockPublisher);

        facade = new OrderFacade(chain, factory, decorator, paymentGateway, pricingGateway, eventPublisher);
    }

    private OrderRequest criarRequest(String tipo, String endereco) {
        OrderRequest request = new OrderRequest();
        request.setClienteNome("Maria Souza");
        request.setTipo(tipo);
        request.setEndereco(endereco);

        OrderItemRequest item = new OrderItemRequest();
        item.setNome("Hambúrguer Artesanal");
        item.setQuantidade(2);
        item.setPrecoUnitario(new BigDecimal("28.00"));
        item.setExtras(List.of("MOLHO_ESPECIAL"));
        request.setItens(List.of(item));

        return request;
    }

    @Test
    @DisplayName("Deve criar pedido DELIVERY com status PENDENTE")
    void deveCriarPedidoDeliveryPendente() {
        Order order = facade.criarPedido(criarRequest("DELIVERY", "Av. Brasil, 500 - Centro"));

        assertNotNull(order.getId());
        assertEquals("Maria Souza", order.getClienteNome());
        assertEquals(OrderType.DELIVERY, order.getTipo());
        assertEquals(OrderStatus.PENDENTE, order.getStatus());
        assertFalse(order.getItens().isEmpty());
        assertTrue(order.getTotal().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("Deve pagar pedido e mudar status para PAGO")
    void devePagarPedido() {
        Order order = facade.criarPedido(criarRequest("DELIVERY", "Av. Brasil, 500 - Centro"));
        Order pago = facade.pagarPedido(order, "PIX");

        assertEquals(OrderStatus.PAGO, pago.getStatus());
        assertEquals("PIX", pago.getFormaPagamento());
    }

    @Test
    @DisplayName("Deve usar o valor ajustado pelo pricing-service quando houver cupom")
    void deveUsarValorAjustadoQuandoHouverCupom() {
        OrderRequest request = criarRequest("DELIVERY", "Av. Brasil, 500 - Centro");
        request.setCupom("PROMO10");

        when(pricingGateway.calcularPreco(anyString(), any(BigDecimal.class), anyString()))
                .thenReturn(new PricingResult(true, new BigDecimal("50.40"), "PROMO10", "10% de desconto aplicado"));

        Order order = facade.criarPedido(request);
        facade.pagarPedido(order, "PIX");

        verify(paymentGateway).processarPagamento(eq(order.getId()), eq(new BigDecimal("50.40")), eq("PIX"));
    }

    @Test
    @DisplayName("Deve criar pedido RETIRADA sem taxa de entrega")
    void deveCriarPedidoRetirada() {
        Order order = facade.criarPedido(criarRequest("RETIRADA", null));

        assertEquals(OrderType.RETIRADA, order.getTipo());
        assertEquals(0, order.getTaxaEntrega().compareTo(BigDecimal.ZERO));
        assertEquals(OrderStatus.PENDENTE, order.getStatus());
    }

    @Test
    @DisplayName("Deve aplicar extras (Decorator) no preço do item")
    void deveAplicarExtrasNoPreco() {
        Order order = facade.criarPedido(criarRequest("RETIRADA", null));

        // 28.00 + 3.50 (molho especial) = 31.50 por unidade
        assertEquals(new BigDecimal("31.50"), order.getItens().get(0).getPrecoUnitario());
    }

    @Test
    @DisplayName("Deve falhar validação e não criar pedido")
    void deveFalharValidacao() {
        OrderRequest request = criarRequest("DELIVERY", "");
        assertThrows(IllegalArgumentException.class, () -> facade.criarPedido(request));
    }
}
