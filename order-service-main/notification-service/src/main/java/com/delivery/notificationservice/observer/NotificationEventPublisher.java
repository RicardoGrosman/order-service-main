package com.delivery.notificationservice.observer;

import com.delivery.notificationservice.model.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class NotificationEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventPublisher.class);

    private final ApplicationEventPublisher eventPublisher;

    public NotificationEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void publicar(Notification notification, NotificationEvent.TipoEvento tipo) {
        NotificationEvent event = new NotificationEvent(notification, tipo);
        log.info("Publicando evento: {} para notificação {}", tipo, notification.getId());
        eventPublisher.publishEvent(event);
    }
}
