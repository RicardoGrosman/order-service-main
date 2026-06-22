package com.delivery.paymentservice.adapter;

import java.util.Map;

/**
 * Interface que abstrai a chamada HTTP ao notification-service.
 * Permite substituição por mock nos testes unitários.
 */
public interface NotificationServiceClient {

    void enviarNotificacao(Map<String, Object> payload);
}
