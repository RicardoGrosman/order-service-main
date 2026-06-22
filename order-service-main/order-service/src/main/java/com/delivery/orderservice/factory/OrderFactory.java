package com.delivery.orderservice.factory;

import com.delivery.orderservice.model.Order;
import com.delivery.orderservice.model.OrderType;

/**
 * PADRÃO FACTORY - Interface da Factory
 * Cada implementação cria um tipo específico de pedido.
 */
public interface OrderFactory {

    Order criarPedido();

    OrderType getTipo();
}
