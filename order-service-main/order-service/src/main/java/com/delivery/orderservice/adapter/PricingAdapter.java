package com.delivery.orderservice.adapter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class PricingAdapter implements PricingGateway {

    private static final Logger log = LoggerFactory.getLogger(PricingAdapter.class);

    private final PricingServiceClient client;

    public PricingAdapter(PricingServiceClient client) {
        this.client = client;
    }

    @Override
    public PricingResult calcularPreco(String pedidoId, BigDecimal valorBase, String cupom) {
        log.info("Adaptando cálculo de preço do pedido {} para o pricing-service", pedidoId);

        Map<String, Object> response = client.calcularPreco(pedidoId, valorBase, cupom);

        if (response == null) {
            throw new RuntimeException("Resposta vazia do pricing-service");
        }

        boolean aprovado = (Boolean) response.get("aprovado");
        BigDecimal valorFinal = new BigDecimal(response.get("valorFinal").toString());
        String mensagem = (String) response.get("mensagem");

        log.info("Resposta do pricing-service: aprovado={}, valorFinal={}", aprovado, valorFinal);
        return new PricingResult(aprovado, valorFinal, cupom, mensagem);
    }
}