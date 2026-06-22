package com.delivery.pricingservice.controller;

import com.delivery.pricingservice.dto.PricingResponse;
import com.delivery.pricingservice.service.PricingService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PricingController.class)
@DisplayName("PricingController - testes HTTP")
class PricingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PricingService pricingService;

    @Test
    @DisplayName("Deve calcular preço com cupom válido")
    void deveCalcularPrecoComCupomValido() throws Exception {
        when(pricingService.calcular(any())).thenReturn(
                new PricingResponse(true, new BigDecimal("90.00"), "PROMO10", "ok"));

        String body = """
                {
                  "pedidoId": "PED-1",
                  "valorBase": 100.00,
                  "cupom": "PROMO10"
                }
                """;

        mockMvc.perform(post("/api/pricing/calcular")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valorFinal").value(90.00))
                .andExpect(jsonPath("$.aprovado").value(true));
    }
}