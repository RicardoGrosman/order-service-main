package com.delivery.pricingservice.service;

import com.delivery.pricingservice.dto.PricingRequest;
import com.delivery.pricingservice.dto.PricingResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class PricingService {

    public PricingResponse calcular(BigDecimal valorBase, String cupom) {
        if (cupom == null || cupom.isBlank()) {
            return new PricingResponse(true, valorBase, cupom, "Sem cupom aplicado");
        }

        return switch (cupom.toUpperCase()) {
            case "PROMO10" -> new PricingResponse(
                    true,
                    valorBase.multiply(new BigDecimal("0.90")).setScale(2, RoundingMode.HALF_UP),
                    cupom,
                    "10% de desconto aplicado");
            case "FRETEGRATIS" -> new PricingResponse(
                    true,
                    BigDecimal.ZERO.setScale(2),
                    cupom,
                    "Pedido gratuito");
            default -> new PricingResponse(
                    true,
                    valorBase,
                    cupom,
                    "Cupom inválido, valor mantido");
        };
    }

    public PricingResponse calcular(PricingRequest request) {
        return calcular(request.getValorBase(), request.getCupom());
    }
}
