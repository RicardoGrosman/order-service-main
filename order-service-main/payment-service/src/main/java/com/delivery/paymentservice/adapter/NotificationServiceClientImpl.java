package com.delivery.paymentservice.adapter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * Implementação REST do NotificationServiceClient.
 * Chama o notification-service via HTTP.
 */
@Component
public class NotificationServiceClientImpl implements NotificationServiceClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceClientImpl.class);

    private final RestTemplate restTemplate;
    private final String notificationServiceUrl;

    public NotificationServiceClientImpl(RestTemplate restTemplate,
                                         @Value("${notification.service.url}") String notificationServiceUrl) {
        this.restTemplate = restTemplate;
        this.notificationServiceUrl = notificationServiceUrl;
    }

    @Override
    public void enviarNotificacao(Map<String, Object> payload) {
        String url = notificationServiceUrl + "/api/notificacoes";
        log.info("Chamando notification-service em: {}", url);
        restTemplate.postForObject(url, payload, Map.class);
    }
}
