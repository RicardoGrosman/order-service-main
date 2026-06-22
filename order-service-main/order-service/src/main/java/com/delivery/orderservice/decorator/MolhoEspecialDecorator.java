package com.delivery.orderservice.decorator;

import java.math.BigDecimal;

/**
 * PADRÃO DECORATOR - Concrete Decorator
 * Adiciona molho especial ao item (+R$3,50).
 */
public class MolhoEspecialDecorator extends OrderItemDecorator {

    private static final BigDecimal TAXA = new BigDecimal("3.50");

    public MolhoEspecialDecorator(OrderItemComponent wrapped) {
        super(wrapped);
    }

    @Override
    public String getDescricao() {
        return wrapped.getDescricao() + " + Molho Especial";
    }

    @Override
    public BigDecimal getPreco() {
        return wrapped.getPreco().add(TAXA);
    }

    @Override
    public String getNomeExtra() {
        return "MOLHO_ESPECIAL";
    }
}
