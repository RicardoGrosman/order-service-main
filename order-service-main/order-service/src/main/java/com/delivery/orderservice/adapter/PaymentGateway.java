package com.delivery.orderservice.adapter;

import java.math.BigDecimal;

/**
 * PADRÃO ADAPTER - Interface alvo
 * Contrato que o nosso sistema espera para processar pagamentos.
 */
public interface PaymentGateway {

    PaymentResult processarPagamento(String pedidoId, BigDecimal valor, String formaPagamento);
}
