package com.delivery.orderservice.decorator;

import java.math.BigDecimal;

/**
 * PADRÃO DECORATOR - Concrete Decorator
 * Adiciona porção extra ao item (+50% do preço base).
 */
public class PorcaoExtraDecorator extends OrderItemDecorator {

    public PorcaoExtraDecorator(OrderItemComponent wrapped) {
        super(wrapped);
    }

    @Override
    public String getDescricao() {
        return wrapped.getDescricao() + " + Porção Extra";
    }

    @Override
    public BigDecimal getPreco() {
        return wrapped.getPreco().multiply(new BigDecimal("1.50"));
    }

    @Override
    public String getNomeExtra() {
        return "PORCAO_EXTRA";
    }
}
