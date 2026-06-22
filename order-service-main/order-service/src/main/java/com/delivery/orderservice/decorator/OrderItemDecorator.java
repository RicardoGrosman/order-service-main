package com.delivery.orderservice.decorator;

import java.math.BigDecimal;

/**
 * PADRÃO DECORATOR - Abstract Decorator
 * Classe base para todos os decoradores de item.
 */
public abstract class OrderItemDecorator implements OrderItemComponent {

    protected final OrderItemComponent wrapped;

    protected OrderItemDecorator(OrderItemComponent wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public String getDescricao() {
        return wrapped.getDescricao();
    }

    @Override
    public BigDecimal getPreco() {
        return wrapped.getPreco();
    }

    /**
     * Retorna o nome do extra para registro.
     */
    public abstract String getNomeExtra();
}
