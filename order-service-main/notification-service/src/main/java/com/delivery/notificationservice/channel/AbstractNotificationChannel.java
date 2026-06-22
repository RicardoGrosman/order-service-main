package com.delivery.notificationservice.channel;

import com.delivery.notificationservice.model.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class AbstractNotificationChannel implements NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(AbstractNotificationChannel.class);

    @Override
    public final ResultadoEnvio enviar(Notification notification) {
        log.info("[{}] Iniciando envio da notificação {}", getCanal(), notification.getId());
        notification.registrarTentativa();

        try {
            validarDestinatario(notification.getDestinatario());

            String mensagem = formatarMensagem(notification);

            boolean entregue = entregar(notification.getDestinatario(), mensagem);

            if (entregue) {
                log.info("[{}] Notificação {} entregue com sucesso", getCanal(), notification.getId());
                return ResultadoEnvio.sucesso(mensagem, descricaoCanal());
            }
            log.warn("[{}] Canal não conseguiu entregar a notificação {}", getCanal(), notification.getId());
            return ResultadoEnvio.falha("Canal " + getCanal() + " não conseguiu entregar a mensagem");

        } catch (IllegalArgumentException ex) {
            log.warn("[{}] Notificação {} rejeitada: {}", getCanal(), notification.getId(), ex.getMessage());
            return ResultadoEnvio.falha(ex.getMessage());
        }
    }

    protected void validarDestinatario(String destinatario) {
        if (destinatario == null || destinatario.isBlank()) {
            throw new IllegalArgumentException("Destinatário é obrigatório para o canal " + getCanal());
        }
    }

    protected abstract String formatarMensagem(Notification notification);

    protected abstract boolean entregar(String destinatario, String mensagem);

    protected abstract String descricaoCanal();
}
