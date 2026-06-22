package com.delivery.notificationservice.facade;

import com.delivery.notificationservice.channel.ChannelRegistry;
import com.delivery.notificationservice.channel.NotificationSender;
import com.delivery.notificationservice.channel.ResultadoEnvio;
import com.delivery.notificationservice.dto.NotificationRequest;
import com.delivery.notificationservice.model.Notification;
import com.delivery.notificationservice.model.NotificationChannel;
import com.delivery.notificationservice.observer.NotificationEvent;
import com.delivery.notificationservice.observer.NotificationEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationFacade {

    private static final Logger log = LoggerFactory.getLogger(NotificationFacade.class);

    private final ChannelRegistry channelRegistry;
    private final NotificationEventPublisher eventPublisher;

    public NotificationFacade(ChannelRegistry channelRegistry, NotificationEventPublisher eventPublisher) {
        this.channelRegistry = channelRegistry;
        this.eventPublisher = eventPublisher;
    }

    public Notification enviar(NotificationRequest request) {
        log.info("=== INICIANDO ENVIO DE NOTIFICACAO ===");

        NotificationChannel canal = resolverCanal(request.getCanal());

        log.info("Etapa 1: Construcao da Notificacao (Builder)");
        Notification notification = Notification.builder()
                .canal(canal)
                .destinatario(request.getDestinatario())
                .assunto(request.getAssunto())
                .conteudo(request.getConteudo())
                .prioridade(request.getPrioridade())
                .referencia(request.getReferenciaTipo(), request.getReferenciaId())
                .build();

        log.info("Etapa 2: Selecao do Canal (Strategy/Registry)");
        NotificationSender sender = channelRegistry.getSender(canal);

        log.info("Etapa 3: Envio (Template Method)");
        ResultadoEnvio resultado = sender.enviar(notification);

        log.info("Etapa 4: Publicacao de Evento (Observer)");
        if (resultado.isSucesso()) {
            notification.marcarEnviada(resultado.getDetalhe());
            eventPublisher.publicar(notification, NotificationEvent.TipoEvento.NOTIFICACAO_ENVIADA);
        } else {
            notification.marcarFalha(resultado.getDetalhe());
            eventPublisher.publicar(notification, NotificationEvent.TipoEvento.NOTIFICACAO_FALHOU);
        }

        log.info("=== NOTIFICACAO {} FINALIZADA - STATUS: {} ===", notification.getId(), notification.getStatus());
        return notification;
    }

    private NotificationChannel resolverCanal(String canal) {
        try {
            return NotificationChannel.valueOf(canal.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException(
                    "Canal de notificação inválido: " + canal +
                    ". Canais válidos: " + channelRegistry.getCanaisDisponiveis());
        }
    }
}
