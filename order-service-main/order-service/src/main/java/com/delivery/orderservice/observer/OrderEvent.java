package com.delivery.orderservice.observer;

import com.delivery.orderservice.model.Order;

/**
 * PADRÃO OBSERVER - Evento de Pedido
 * Encapsula os dados do evento publicado quando o estado de um pedido muda.
 */
public class OrderEvent {

    public enum TipoEvento {
        PEDIDO_CRIADO,
        PEDIDO_ATUALIZADO,
        PEDIDO_CANCELADO
    }

    private final Order order;
    private final TipoEvento tipoEvento;

    public OrderEvent(Order order, TipoEvento tipoEvento) {
        this.order = order;
        this.tipoEvento = tipoEvento;
    }

    public Order getOrder() { return order; }
    public TipoEvento getTipoEvento() { return tipoEvento; }
}
