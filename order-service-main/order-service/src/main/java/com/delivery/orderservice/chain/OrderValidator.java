package com.delivery.orderservice.chain;

import com.delivery.orderservice.dto.OrderRequest;

/**
 * PADRÃO CHAIN OF RESPONSIBILITY - Handler abstrato
 * Cada validador verifica uma regra e passa para o próximo da cadeia.
 */
public abstract class OrderValidator {

    private OrderValidator next;

    /**
     * Define o próximo validador na cadeia e retorna-o (para encadeamento fluente).
     */
    public OrderValidator setNext(OrderValidator next) {
        this.next = next;
        return next;
    }

    /**
     * Valida o pedido e delega ao próximo validador.
     * Lança exceção caso a validação falhe.
     */
    public void validar(OrderRequest request) {
        doValidation(request);
        if (next != null) {
            next.validar(request);
        }
    }

    protected abstract void doValidation(OrderRequest request);
}
