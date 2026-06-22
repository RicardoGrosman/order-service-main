package com.delivery.notificationservice.channel;

import com.delivery.notificationservice.model.Notification;
import com.delivery.notificationservice.model.NotificationChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SmsChannel extends AbstractNotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(SmsChannel.class);
    private static final int LIMITE_CARACTERES = 160;

    @Override
    public NotificationChannel getCanal() {
        return NotificationChannel.SMS;
    }

    @Override
    protected String formatarMensagem(Notification notification) {
        String texto = notification.getConteudo();
        if (texto != null && texto.length() > LIMITE_CARACTERES) {
            texto = texto.substring(0, LIMITE_CARACTERES - 3) + "...";
        }
        return texto;
    }

    @Override
    protected boolean entregar(String destinatario, String mensagem) {
        log.info("[SMS] Enviando SMS para {} ({} caracteres): {}", destinatario, mensagem.length(), mensagem);
        return true;
    }

    @Override
    protected String descricaoCanal() {
        return "SMS enviado com sucesso";
    }
}
