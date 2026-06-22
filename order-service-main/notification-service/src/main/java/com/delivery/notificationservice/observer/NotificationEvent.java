package com.delivery.notificationservice.observer;

import com.delivery.notificationservice.model.Notification;

public class NotificationEvent {

    public enum TipoEvento {
        NOTIFICACAO_ENVIADA,
        NOTIFICACAO_FALHOU
    }

    private final Notification notification;
    private final TipoEvento tipoEvento;

    public NotificationEvent(Notification notification, TipoEvento tipoEvento) {
        this.notification = notification;
        this.tipoEvento = tipoEvento;
    }

    public Notification getNotification() { return notification; }
    public TipoEvento getTipoEvento() { return tipoEvento; }
}
