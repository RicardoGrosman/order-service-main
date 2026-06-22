package com.delivery.pricingservice.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("PricingService - cálculos de preço")
class PricingServiceTest {

    private final PricingService pricingService = new PricingService();

    @Test
    @DisplayName("Deve aplicar desconto de 10% para cupom PROMO10")
    void deveAplicarDescontoDezPorcento() {
        var response = pricingService.calcular(new BigDecimal("100.00"), "PROMO10");

        assertTrue(response.isAprovado());
        assertEquals(new BigDecimal("90.00"), response.getValorFinal());
    }

    @Test
    @DisplayName("Deve zerar o valor para cupom FRETEGRATIS")
    void deveZerarValorParaCupomGratis() {
        var response = pricingService.calcular(new BigDecimal("49.90"), "FRETEGRATIS");

        assertTrue(response.isAprovado());
        assertEquals(BigDecimal.ZERO.setScale(2), response.getValorFinal());
    }

    @Test
    @DisplayName("Deve manter valor original quando cupom for inválido")
    void deveManterValorQuandoCupomInvalido() {
        var response = pricingService.calcular(new BigDecimal("80.00"), "INVALIDO");

        assertTrue(response.isAprovado());
        assertEquals(new BigDecimal("80.00"), response.getValorFinal());
    }
}
