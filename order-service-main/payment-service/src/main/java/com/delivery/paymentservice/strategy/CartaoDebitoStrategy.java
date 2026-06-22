package com.delivery.paymentservice.strategy;

import com.delivery.paymentservice.dto.PaymentRequest;
import com.delivery.paymentservice.dto.PaymentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

/**
 * PADRÃO STRATEGY - Estratégia Cartão de Débito
 * Aplica taxa menor (1.5%) e débito é imediato na conta.
 */
@Component
public class CartaoDebitoStrategy implements PaymentStrategy {

    private static final Logger log = LoggerFactory.getLogger(CartaoDebitoStrategy.class);
    private static final BigDecimal TAXA = new BigDecimal("0.015");

    @Override
    public PaymentResponse processar(PaymentRequest request) {
        log.info("[CARTAO_DEBITO] Processando pagamento de R${} para pedido {}", request.getValor(), request.getPedidoId());

        BigDecimal taxa = request.getValor().multiply(TAXA).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalComTaxa = request.getValor().add(taxa);

        String transacaoId = "CD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        log.info("[CARTAO_DEBITO] Taxa aplicada: R${} | Total: R${} | Transação: {}", taxa, totalComTaxa, transacaoId);

        return new PaymentResponse(
                true,
                transacaoId,
                request.getPedidoId(),
                totalComTaxa,
                "CARTAO_DEBITO",
                String.format("Cartão de débito aprovado. Taxa de 1.5%% aplicada: +R$%s", taxa)
        );
    }

    @Override
    public String getFormaPagamento() {
        return "CARTAO_DEBITO";
    }
}
