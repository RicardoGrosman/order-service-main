package com.delivery.notificationservice.channel;

import com.delivery.notificationservice.model.Notification;
import com.delivery.notificationservice.model.NotificationChannel;

public interface NotificationSender {
    ResultadoEnvio enviar(Notification notification);

    NotificationChannel getCanal();
}
