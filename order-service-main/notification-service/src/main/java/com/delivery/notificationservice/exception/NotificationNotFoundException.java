package com.delivery.notificationservice.exception;

public class NotificationNotFoundException extends RuntimeException {

    public NotificationNotFoundException(String id) {
        super("Notificação não encontrada para o id: " + id);
    }
}
