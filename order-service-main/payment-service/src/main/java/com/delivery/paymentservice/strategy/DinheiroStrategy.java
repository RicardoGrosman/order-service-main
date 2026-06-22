package com.delivery.paymentservice.strategy;

import com.delivery.paymentservice.dto.PaymentRequest;
import com.delivery.paymentservice.dto.PaymentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * PADRÃO STRATEGY - Estratégia Dinheiro
 * Sem taxa, pagamento na entrega. Requer troco se necessário.
 */
@Component
public class DinheiroStrategy implements PaymentStrategy {

    private static final Logger log = LoggerFactory.getLogger(DinheiroStrategy.class);

    @Override
    public PaymentResponse processar(PaymentRequest request) {
        log.info("[DINHEIRO] Registrando pagamento em dinheiro de R${} para pedido {}", request.getValor(), request.getPedidoId());

        String transacaoId = "DIN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        log.info("[DINHEIRO] Pagamento registrado para cobrança na entrega. Transação: {}", transacaoId);

        return new PaymentResponse(
                true,
                transacaoId,
                request.getPedidoId(),
                request.getValor(),
                "DINHEIRO",
                "Pagamento em dinheiro registrado. Valor a cobrar na entrega: R$" + request.getValor()
        );
    }

    @Override
    public String getFormaPagamento() {
        return "DINHEIRO";
    }
}
