package com.delivery.paymentservice.observer;

import com.delivery.paymentservice.dto.PaymentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * PADRÃO OBSERVER - Publisher
 * Publica eventos de pagamento usando o ApplicationEventPublisher do Spring.
 */
@Component
public class PaymentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventPublisher.class);

    private final ApplicationEventPublisher eventPublisher;

    public PaymentEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void publicar(PaymentResponse response, PaymentEvent.TipoEvento tipo) {
        PaymentEvent event = new PaymentEvent(response, tipo);
        log.info("Publicando evento: {} para pedido {}", tipo, response.getPedidoId());
        eventPublisher.publishEvent(event);
    }
}
