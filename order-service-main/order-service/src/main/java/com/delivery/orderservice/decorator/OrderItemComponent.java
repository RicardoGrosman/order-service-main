package com.delivery.orderservice.decorator;

import java.math.BigDecimal;

/**
 * PADRÃO DECORATOR - Interface Component
 * Define o contrato para itens de pedido e seus decoradores.
 */
public interface OrderItemComponent {

    String getDescricao();

    BigDecimal getPreco();
}
