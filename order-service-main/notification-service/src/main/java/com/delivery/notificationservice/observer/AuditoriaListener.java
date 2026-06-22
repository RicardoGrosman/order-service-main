package com.delivery.notificationservice.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class AuditoriaListener {

    private static final Logger log = LoggerFactory.getLogger(AuditoriaListener.class);

    @EventListener
    public void onNotificationEvent(NotificationEvent event) {
        log.info("[AUDITORIA] Evento={} | Notificacao={} | Canal={} | Destinatario={} | Status={} | Ref={}:{}",
                event.getTipoEvento(),
                event.getNotification().getId(),
                event.getNotification().getCanal(),
                event.getNotification().getDestinatario(),
                event.getNotification().getStatus(),
                event.getNotification().getReferenciaTipo(),
                event.getNotification().getReferenciaId());
    }
}
