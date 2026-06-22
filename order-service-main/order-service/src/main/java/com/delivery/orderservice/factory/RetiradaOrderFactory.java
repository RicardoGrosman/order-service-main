package com.delivery.orderservice.factory;

import com.delivery.orderservice.model.Order;
import com.delivery.orderservice.model.OrderType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * PADRÃO FACTORY - Concrete Factory
 * Cria pedidos do tipo RETIRADA sem taxa de entrega.
 */
@Component
public class RetiradaOrderFactory implements OrderFactory {

    @Override
    public Order criarPedido() {
        Order order = new Order();
        order.setTipo(OrderType.RETIRADA);
        order.setTaxaEntrega(BigDecimal.ZERO);
        return order;
    }

    @Override
    public OrderType getTipo() {
        return OrderType.RETIRADA;
    }
}
