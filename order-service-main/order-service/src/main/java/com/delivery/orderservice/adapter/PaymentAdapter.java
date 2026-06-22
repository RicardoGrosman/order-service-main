package com.delivery.orderservice.adapter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

/**
 * PADRÃO ADAPTER - Adapter
 * Adapta a chamada ao payment-service (REST) para o contrato PaymentGateway.
 * Converte nossos tipos para o formato esperado pelo payment-service e vice-versa.
 */
@Component
public class PaymentAdapter implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(PaymentAdapter.class);

    private final PaymentServiceClient client;

    public PaymentAdapter(PaymentServiceClient client) {
        this.client = client;
    }

    @Override
    public PaymentResult processarPagamento(String pedidoId, BigDecimal valor, String formaPagamento) {
        log.info("Adaptando pagamento do pedido {} para o payment-service", pedidoId);

        Map<String, Object> response = client.processarPagamento(pedidoId, valor, formaPagamento);

        if (response == null) {
            throw new RuntimeException("Resposta vazia do payment-service");
        }

        boolean aprovado = (Boolean) response.get("aprovado");
        String transacaoId = (String) response.get("transacaoId");
        String mensagem = (String) response.get("mensagem");

        log.info("Resposta do payment-service: aprovado={}, transacao={}", aprovado, transacaoId);
        return new PaymentResult(aprovado, transacaoId, mensagem);
    }
}
