package com.delivery.orderservice.adapter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PADRÃO ADAPTER - Adapter
 * Adapta o contrato interno {@link NotificationGateway} para a chamada REST ao
 * notification-service (mesmo estilo do PaymentAdapter).
 *
 * A notificação é best-effort: uma falha de comunicação com o notification-service
 * é registrada como warning e NÃO interrompe o fluxo de pedido.
 */
@Component
public class NotificationAdapter implements NotificationGateway {

    private static final Logger log = LoggerFactory.getLogger(NotificationAdapter.class);

    private final NotificationServiceClient client;

    public NotificationAdapter(NotificationServiceClient client) {
        this.client = client;
    }

    @Override
    public void notificar(String canal, String destinatario, String assunto,
                          String conteudo, String referenciaTipo, String referenciaId) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("canal", canal);
            payload.put("destinatario", destinatario);
            payload.put("assunto", assunto);
            payload.put("conteudo", conteudo);
            payload.put("referenciaTipo", referenciaTipo);
            payload.put("referenciaId", referenciaId);

            client.enviarNotificacao(payload);
            log.info("Notificação despachada ao notification-service: canal={}, ref={}:{}",
                    canal, referenciaTipo, referenciaId);
        } catch (Exception e) {
            log.warn("Falha ao notificar via notification-service (ignorada - best-effort): {}", e.getMessage());
        }
    }
}
