package com.delivery.orderservice.adapter;

import java.math.BigDecimal;
import java.util.Map;

public interface PricingServiceClient {

    Map<String, Object> calcularPreco(String pedidoId, BigDecimal valorBase, String cupom);
}