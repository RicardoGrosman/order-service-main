package com.delivery.orderservice.adapter;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Interface que abstrai a chamada HTTP ao payment-service.
 * Permite substituição por mock nos testes unitários.
 */
public interface PaymentServiceClient {

    Map<String, Object> processarPagamento(String pedidoId, BigDecimal valor, String formaPagamento);
}
