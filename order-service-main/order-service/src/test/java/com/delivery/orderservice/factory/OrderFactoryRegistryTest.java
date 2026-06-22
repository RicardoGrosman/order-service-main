package com.delivery.orderservice.factory;

import com.delivery.orderservice.model.Order;
import com.delivery.orderservice.model.OrderType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Factory Registry - Criação de pedidos sem switch")
class OrderFactoryRegistryTest {

    private OrderFactoryRegistry registry;

    @BeforeEach
    void setUp() {
        List<OrderFactory> factories = List.of(
                new DeliveryOrderFactory(),
                new RetiradaOrderFactory()
        );
        registry = new OrderFactoryRegistry(factories);
    }

    @Test
    @DisplayName("Deve criar pedido DELIVERY com taxa de entrega")
    void deveCriarPedidoDelivery() {
        Order order = registry.criarPedido("DELIVERY");

        assertNotNull(order);
        assertEquals(OrderType.DELIVERY, order.getTipo());
        assertTrue(order.getTaxaEntrega().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("Deve criar pedido RETIRADA sem taxa de entrega")
    void deveCriarPedidoRetirada() {
        Order order = registry.criarPedido("RETIRADA");

        assertNotNull(order);
        assertEquals(OrderType.RETIRADA, order.getTipo());
        assertEquals(0, order.getTaxaEntrega().compareTo(BigDecimal.ZERO));
    }

    @Test
    @DisplayName("Deve aceitar tipo em minúsculas")
    void deveAceitarMinusculas() {
        Order order = registry.criarPedido("delivery");
        assertEquals(OrderType.DELIVERY, order.getTipo());
    }

    @Test
    @DisplayName("Deve lançar exceção para tipo inválido")
    void deveLancarExcecaoTipoInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> registry.criarPedido("INVALIDO"));
    }
}
