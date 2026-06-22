package com.delivery.orderservice.adapter;

import java.math.BigDecimal;

/**
 * Contrato para o microsserviço de pricing.
 */
public interface PricingGateway {

    PricingResult calcularPreco(String pedidoId, BigDecimal valorBase, String cupom);
}