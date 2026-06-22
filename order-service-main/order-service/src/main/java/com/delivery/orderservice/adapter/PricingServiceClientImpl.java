package com.delivery.orderservice.adapter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Component
public class PricingServiceClientImpl implements PricingServiceClient {

    private static final Logger log = LoggerFactory.getLogger(PricingServiceClientImpl.class);

    private final RestTemplate restTemplate;
    private final String pricingServiceUrl;

    public PricingServiceClientImpl(RestTemplate restTemplate,
                                    @Value("${pricing.service.url}") String pricingServiceUrl) {
        this.restTemplate = restTemplate;
        this.pricingServiceUrl = pricingServiceUrl;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> calcularPreco(String pedidoId, BigDecimal valorBase, String cupom) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("pedidoId", pedidoId);
        requestBody.put("valorBase", valorBase);
        requestBody.put("cupom", cupom);

        String url = pricingServiceUrl + "/api/pricing/calcular";
        log.info("Chamando pricing-service em: {}", url);

        return restTemplate.postForObject(url, requestBody, Map.class);
    }
}