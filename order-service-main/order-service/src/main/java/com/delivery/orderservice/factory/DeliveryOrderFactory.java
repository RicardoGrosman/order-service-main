package com.delivery.orderservice.factory;

import com.delivery.orderservice.model.Order;
import com.delivery.orderservice.model.OrderType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * PADRÃO FACTORY - Concrete Factory
 * Cria pedidos do tipo DELIVERY com taxa de entrega.
 */
@Component
public class DeliveryOrderFactory implements OrderFactory {

    private static final BigDecimal TAXA_ENTREGA = new BigDecimal("8.50");

    @Override
    public Order criarPedido() {
        Order order = new Order();
        order.setTipo(OrderType.DELIVERY);
        order.setTaxaEntrega(TAXA_ENTREGA);
        return order;
    }

    @Override
    public OrderType getTipo() {
        return OrderType.DELIVERY;
    }
}
