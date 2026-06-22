package com.delivery.orderservice.adapter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Implementação REST do PaymentServiceClient.
 * Chama o payment-service via HTTP.
 */
@Component
public class PaymentServiceClientImpl implements PaymentServiceClient {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceClientImpl.class);

    private final RestTemplate restTemplate;
    private final String paymentServiceUrl;

    public PaymentServiceClientImpl(RestTemplate restTemplate,
                                    @Value("${payment.service.url}") String paymentServiceUrl) {
        this.restTemplate = restTemplate;
        this.paymentServiceUrl = paymentServiceUrl;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> processarPagamento(String pedidoId, BigDecimal valor, String formaPagamento) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("pedidoId", pedidoId);
        requestBody.put("valor", valor);
        requestBody.put("formaPagamento", formaPagamento);

        String url = paymentServiceUrl + "/api/pagamentos";
        log.info("Chamando payment-service em: {}", url);

        return restTemplate.postForObject(url, requestBody, Map.class);
    }
}
