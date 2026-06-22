package com.delivery.orderservice.observer;

import com.delivery.orderservice.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * PADRÃO OBSERVER - Publisher
 * Publica eventos de pedido usando o ApplicationEventPublisher do Spring.
 */
@Component
public class OrderEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(OrderEventPublisher.class);

    private final ApplicationEventPublisher eventPublisher;

    public OrderEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void publicar(Order order, OrderEvent.TipoEvento tipo) {
        OrderEvent event = new OrderEvent(order, tipo);
        log.info("Publicando evento: {} para pedido {}", tipo, order.getId());
        eventPublisher.publishEvent(event);
    }
}
