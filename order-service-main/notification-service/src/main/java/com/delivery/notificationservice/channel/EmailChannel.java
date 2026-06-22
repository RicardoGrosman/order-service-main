package com.delivery.notificationservice.channel;

import com.delivery.notificationservice.model.Notification;
import com.delivery.notificationservice.model.NotificationChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EmailChannel extends AbstractNotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(EmailChannel.class);

    @Override
    public NotificationChannel getCanal() {
        return NotificationChannel.EMAIL;
    }

    @Override
    protected String formatarMensagem(Notification notification) {
        String assunto = notification.getAssunto() != null ? notification.getAssunto() : "Notificação Delivery";
        return "Assunto: " + assunto + "\n\n"
                + "Olá " + notification.getDestinatario() + ",\n\n"
                + notification.getConteudo() + "\n\n"
                + "Atenciosamente,\nEquipe Delivery";
    }

    @Override
    protected boolean entregar(String destinatario, String mensagem) {
        log.info("[EMAIL] Enviando e-mail para {}:\n{}", destinatario, mensagem);
        return true;
    }

    @Override
    protected String descricaoCanal() {
        return "E-mail enviado com sucesso";
    }
}
