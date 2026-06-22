package com.delivery.orderservice.decorator;

import java.math.BigDecimal;

/**
 * PADRÃO DECORATOR - Concrete Component
 * Representa o item base do pedido sem extras.
 */
public class BaseOrderItem implements OrderItemComponent {

    private final String descricao;
    private final BigDecimal preco;

    public BaseOrderItem(String descricao, BigDecimal preco) {
        this.descricao = descricao;
        this.preco = preco;
    }

    @Override
    public String getDescricao() {
        return descricao;
    }

    @Override
    public BigDecimal getPreco() {
        return preco;
    }
}
