package com.delivery.notificationservice.channel;

import com.delivery.notificationservice.model.Notification;
import com.delivery.notificationservice.model.NotificationChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class PushChannel extends AbstractNotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(PushChannel.class);

    @Override
    public NotificationChannel getCanal() {
        return NotificationChannel.PUSH;
    }

    @Override
    protected String formatarMensagem(Notification notification) {
        String titulo = notification.getAssunto() != null ? notification.getAssunto() : "Delivery";
        return titulo + " | " + notification.getConteudo();
    }

    @Override
    protected boolean entregar(String destinatario, String mensagem) {
        log.info("[PUSH] Enviando push para o dispositivo de {}: {}", destinatario, mensagem);
        return true;
    }

    @Override
    protected String descricaoCanal() {
        return "Push notification enviada com sucesso";
    }
}
