package com.delivery.orderservice.service;

import com.delivery.orderservice.adapter.PaymentGateway;
import com.delivery.orderservice.adapter.PaymentResult;
import com.delivery.orderservice.adapter.PricingGateway;
import com.delivery.orderservice.chain.EnderecoValidator;
import com.delivery.orderservice.chain.ItensValidator;
import com.delivery.orderservice.chain.OrderValidator;
import com.delivery.orderservice.decorator.DecoratorRegistry;
import com.delivery.orderservice.dto.OrderItemRequest;
import com.delivery.orderservice.dto.OrderRequest;
import com.delivery.orderservice.factory.DeliveryOrderFactory;
import com.delivery.orderservice.factory.OrderFactoryRegistry;
import com.delivery.orderservice.factory.RetiradaOrderFactory;
import com.delivery.orderservice.facade.OrderFacade;
import com.delivery.orderservice.model.Order;
import com.delivery.orderservice.model.OrderStatus;
import com.delivery.orderservice.observer.OrderEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("OrderService - Gerenciamento de pedidos")
class OrderServiceTest {

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        ItensValidator itens = new ItensValidator();
        EnderecoValidator endereco = new EnderecoValidator();
        itens.setNext(endereco);
        OrderValidator chain = itens;

        OrderFactoryRegistry factory = new OrderFactoryRegistry(
                List.of(new DeliveryOrderFactory(), new RetiradaOrderFactory()));

        DecoratorRegistry decorator = new DecoratorRegistry();

        PaymentGateway paymentGateway = mock(PaymentGateway.class);
        when(paymentGateway.processarPagamento(anyString(), any(BigDecimal.class), anyString()))
                .thenReturn(new PaymentResult(true, "TEST-PAY", "Aprovado"));

        PricingGateway pricingGateway = mock(PricingGateway.class);

        ApplicationEventPublisher mockPublisher = mock(ApplicationEventPublisher.class);
        OrderEventPublisher eventPublisher = new OrderEventPublisher(mockPublisher);

        OrderFacade facade = new OrderFacade(
                chain,
                factory,
                decorator,
                paymentGateway,
                pricingGateway,
                eventPublisher);
        orderService = new OrderService(facade, eventPublisher);
    }

    private OrderRequest criarRequest() {
        OrderRequest request = new OrderRequest();
        request.setClienteNome("João Silva");
        request.setTipo("DELIVERY");
        request.setEndereco("Rua das Flores, 123");

        OrderItemRequest item = new OrderItemRequest();
        item.setNome("Pizza");
        item.setQuantidade(1);
        item.setPrecoUnitario(new BigDecimal("40.00"));
        request.setItens(List.of(item));

        return request;
    }

    @Test
    @DisplayName("Deve criar pedido com status PENDENTE")
    void deveCriarPedidoPendente() {
        Order order = orderService.criarPedido(criarRequest());

        assertNotNull(order.getId());
        assertEquals("João Silva", order.getClienteNome());
        assertEquals(OrderStatus.PENDENTE, order.getStatus());
    }

    @Test
    @DisplayName("Deve pagar pedido e mudar status para PAGO")
    void devePagarPedido() {
        Order criado = orderService.criarPedido(criarRequest());
        Order pago = orderService.pagarPedido(criado.getId(), "PIX");

        assertEquals(OrderStatus.PAGO, pago.getStatus());
        assertEquals("PIX", pago.getFormaPagamento());
    }

    @Test
    @DisplayName("Deve lançar exceção ao tentar pagar pedido já pago")
    void deveLancarExcecaoAoPagarPedidoJaPago() {
        Order criado = orderService.criarPedido(criarRequest());
        orderService.pagarPedido(criado.getId(), "PIX");

        assertThrows(IllegalStateException.class,
                () -> orderService.pagarPedido(criado.getId(), "PIX"));
    }

    @Test
    @DisplayName("Deve listar todos os pedidos criados")
    void deveListarPedidos() {
        orderService.criarPedido(criarRequest());
        orderService.criarPedido(criarRequest());

        assertEquals(2, orderService.listarPedidos().size());
    }

    @Test
    @DisplayName("Deve buscar pedido por ID")
    void deveBuscarPorId() {
        Order criado = orderService.criarPedido(criarRequest());

        assertTrue(orderService.buscarPorId(criado.getId()).isPresent());
    }

    @Test
    @DisplayName("Deve retornar vazio para ID inexistente")
    void deveRetornarVazioParaIdInexistente() {
        assertTrue(orderService.buscarPorId("INEXISTENTE").isEmpty());
    }

    @Test
    @DisplayName("Deve atualizar status do pedido")
    void deveAtualizarStatus() {
        Order criado = orderService.criarPedido(criarRequest());
        Order atualizado = orderService.atualizarStatus(criado.getId(), OrderStatus.EM_PREPARO);

        assertEquals(OrderStatus.EM_PREPARO, atualizado.getStatus());
    }

    @Test
    @DisplayName("Deve lançar exceção ao atualizar pedido inexistente")
    void deveLancarExcecaoAoAtualizarInexistente() {
        assertThrows(IllegalArgumentException.class,
                () -> orderService.atualizarStatus("INEXISTENTE", OrderStatus.EM_PREPARO));
    }

    @Test
    @DisplayName("Deve cancelar pedido")
    void deveCancelarPedido() {
        Order criado = orderService.criarPedido(criarRequest());
        orderService.cancelarPedido(criado.getId());

        assertEquals(OrderStatus.CANCELADO, orderService.buscarPorId(criado.getId()).get().getStatus());
    }

    @Test
    @DisplayName("Deve lançar exceção ao cancelar pedido inexistente")
    void deveLancarExcecaoAoCancelarInexistente() {
        assertThrows(IllegalArgumentException.class,
                () -> orderService.cancelarPedido("INEXISTENTE"));
    }
}
