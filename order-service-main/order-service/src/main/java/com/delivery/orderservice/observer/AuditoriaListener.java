package com.delivery.orderservice.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * PADRÃO OBSERVER - Listener de Auditoria
 * Registra todos os eventos de pedido para fins de auditoria.
 */
@Component
public class AuditoriaListener {

    private static final Logger log = LoggerFactory.getLogger(AuditoriaListener.class);

    @EventListener
    public void onOrderEvent(OrderEvent event) {
        log.info("[AUDITORIA] Evento={} | Pedido={} | Cliente={} | Status={} | Tipo={} | Total=R${}",
                event.getTipoEvento(),
                event.getOrder().getId(),
                event.getOrder().getClienteNome(),
                event.getOrder().getStatus(),
                event.getOrder().getTipo(),
                event.getOrder().getTotal());
    }
}
