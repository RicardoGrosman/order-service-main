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
 * PADRÃO STRATEGY - Estratégia Cartão de Crédito
 * Aplica taxa de 2.99% e simula autorização junto à operadora.
 */
@Component
public class CartaoCreditoStrategy implements PaymentStrategy {

    private static final Logger log = LoggerFactory.getLogger(CartaoCreditoStrategy.class);
    private static final BigDecimal TAXA = new BigDecimal("0.0299");

    @Override
    public PaymentResponse processar(PaymentRequest request) {
        log.info("[CARTAO_CREDITO] Processando pagamento de R${} para pedido {}", request.getValor(), request.getPedidoId());

        BigDecimal taxa = request.getValor().multiply(TAXA).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalComTaxa = request.getValor().add(taxa);

        String transacaoId = "CC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        log.info("[CARTAO_CREDITO] Taxa aplicada: R${} | Total com taxa: R${} | Transação: {}", taxa, totalComTaxa, transacaoId);

        return new PaymentResponse(
                true,
                transacaoId,
                request.getPedidoId(),
                totalComTaxa,
                "CARTAO_CREDITO",
                String.format("Cartão de crédito aprovado. Taxa de 2.99%% aplicada: +R$%s", taxa)
        );
    }

    @Override
    public String getFormaPagamento() {
        return "CARTAO_CREDITO";
    }
}
