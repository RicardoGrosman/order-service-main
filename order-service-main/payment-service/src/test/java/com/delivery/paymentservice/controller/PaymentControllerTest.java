package com.delivery.paymentservice.controller;

import com.delivery.paymentservice.dto.PaymentResponse;
import com.delivery.paymentservice.service.PaymentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PaymentController.class)
@DisplayName("PaymentController - Testes de integração HTTP (MockMvc)")
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PaymentService paymentService;

    private PaymentResponse criarRespostaMock(boolean aprovado) {
        return new PaymentResponse(aprovado, "PIX-ABC123", "PED-001",
                new BigDecimal("50.00"), "PIX",
                aprovado ? "Pagamento aprovado" : "Pagamento recusado");
    }

    @Test
    @DisplayName("POST /api/pagamentos - Deve processar pagamento e retornar 201")
    void deveProcessarPagamento() throws Exception {
        when(paymentService.processarPagamento(any())).thenReturn(criarRespostaMock(true));

        String body = """
                {
                  "pedidoId": "PED-001",
                  "valor": 50.00,
                  "formaPagamento": "PIX"
                }
                """;

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.aprovado").value(true))
                .andExpect(jsonPath("$.transacaoId").value("PIX-ABC123"));
    }

    @Test
    @DisplayName("POST /api/pagamentos - Sem forma de pagamento deve retornar 400")
    void deveRetornar400SemFormaPagamento() throws Exception {
        String body = """
                {
                  "pedidoId": "PED-001",
                  "valor": 50.00
                }
                """;

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/pagamentos - Deve listar pagamentos")
    void deveListarPagamentos() throws Exception {
        when(paymentService.listarPagamentos()).thenReturn(List.of(criarRespostaMock(true)));

        mockMvc.perform(get("/api/pagamentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("GET /api/pagamentos/{transacaoId} - Deve buscar pagamento existente")
    void deveBuscarPagamentoExistente() throws Exception {
        when(paymentService.buscarPorTransacao(eq("PIX-ABC123")))
                .thenReturn(Optional.of(criarRespostaMock(true)));

        mockMvc.perform(get("/api/pagamentos/PIX-ABC123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transacaoId").value("PIX-ABC123"));
    }

    @Test
    @DisplayName("GET /api/pagamentos/{transacaoId} - Deve retornar 404 para transação inexistente")
    void deveRetornar404ParaTransacaoInexistente() throws Exception {
        when(paymentService.buscarPorTransacao(eq("INEXISTENTE"))).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/pagamentos/INEXISTENTE"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/pagamentos/formas - Deve listar formas disponíveis")
    void deveListarFormasDisponiveis() throws Exception {
        when(paymentService.listarFormasDisponiveis())
                .thenReturn(List.of("PIX", "CARTAO_CREDITO", "CARTAO_DEBITO", "DINHEIRO"));

        mockMvc.perform(get("/api/pagamentos/formas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
    }
}
