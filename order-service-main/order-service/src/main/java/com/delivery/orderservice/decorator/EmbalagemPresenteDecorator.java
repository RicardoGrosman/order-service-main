package com.delivery.orderservice.decorator;

import java.math.BigDecimal;

/**
 * PADRÃO DECORATOR - Concrete Decorator
 * Adiciona embalagem de presente ao item (+R$5,00).
 */
public class EmbalagemPresenteDecorator extends OrderItemDecorator {

    private static final BigDecimal TAXA = new BigDecimal("5.00");

    public EmbalagemPresenteDecorator(OrderItemComponent wrapped) {
        super(wrapped);
    }

    @Override
    public String getDescricao() {
        return wrapped.getDescricao() + " + Embalagem Presente";
    }

    @Override
    public BigDecimal getPreco() {
        return wrapped.getPreco().add(TAXA);
    }

    @Override
    public String getNomeExtra() {
        return "EMBALAGEM_PRESENTE";
    }
}
