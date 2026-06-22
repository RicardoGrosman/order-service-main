package com.delivery.orderservice.adapter;

/**
 * PADRÃO ADAPTER - Contrato interno (Target)
 * Abstração de notificação usada pelo order-service. O {@link NotificationAdapter}
 * adapta este contrato para a chamada REST ao notification-service.
 */
public interface NotificationGateway {

    void notificar(String canal, String destinatario, String assunto,
                   String conteudo, String referenciaTipo, String referenciaId);
}
