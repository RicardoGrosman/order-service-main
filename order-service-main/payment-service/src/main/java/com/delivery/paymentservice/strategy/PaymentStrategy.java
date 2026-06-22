package com.delivery.paymentservice.strategy;

import com.delivery.paymentservice.dto.PaymentRequest;
import com.delivery.paymentservice.dto.PaymentResponse;

/**
 * PADRÃO STRATEGY - Interface da estratégia
 * Define o contrato para todas as formas de pagamento.
 * Cada implementação encapsula o algoritmo de uma forma específica.
 */
public interface PaymentStrategy {

    PaymentResponse processar(PaymentRequest request);

    String getFormaPagamento();
}
