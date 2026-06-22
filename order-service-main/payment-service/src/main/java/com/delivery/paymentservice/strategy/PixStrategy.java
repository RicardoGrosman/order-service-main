package com.delivery.paymentservice.strategy;

import com.delivery.paymentservice.dto.PaymentRequest;
import com.delivery.paymentservice.dto.PaymentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * PADRÃO STRATEGY - Estratégia PIX
 * PIX é instantâneo, sem taxa e aceita qualquer valor.
 */
@Component
public class PixStrategy implements PaymentStrategy {

    private static final Logger log = LoggerFactory.getLogger(PixStrategy.class);

    @Override
    public PaymentResponse processar(PaymentRequest request) {
        log.info("[PIX] Processando pagamento de R${} para pedido {}", request.getValor(), request.getPedidoId());

        String transacaoId = "PIX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String chavePix = "delivery@pagamento.com";

        log.info("[PIX] Chave PIX gerada: {} | Transação: {}", chavePix, transacaoId);

        return new PaymentResponse(
                true,
                transacaoId,
                request.getPedidoId(),
                request.getValor(),
                "PIX",
                "Pagamento PIX aprovado instantaneamente. Chave: " + chavePix
        );
    }

    @Override
    public String getFormaPagamento() {
        return "PIX";
    }
}
