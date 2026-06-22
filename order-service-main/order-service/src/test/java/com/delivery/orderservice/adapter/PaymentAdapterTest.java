package com.delivery.orderservice.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("PaymentAdapter - Integração com payment-service")
class PaymentAdapterTest {

    private PaymentServiceClient client;
    private PaymentAdapter adapter;

    @BeforeEach
    void setUp() {
        client = mock(PaymentServiceClient.class);
        adapter = new PaymentAdapter(client);
    }

    @Test
    @DisplayName("Deve retornar pagamento aprovado quando payment-service aprovar")
    void deveRetornarPagamentoAprovado() {
        when(client.processarPagamento(anyString(), any(), anyString()))
                .thenReturn(Map.of("aprovado", true, "transacaoId", "PIX-ABC123", "mensagem", "Pagamento aprovado"));

        PaymentResult result = adapter.processarPagamento("PED-001", new BigDecimal("50.00"), "PIX");

        assertTrue(result.isAprovado());
        assertEquals("PIX-ABC123", result.getTransacaoId());
        assertEquals("Pagamento aprovado", result.getMensagem());
    }

    @Test
    @DisplayName("Deve retornar pagamento recusado quando payment-service recusar")
    void deveRetornarPagamentoRecusado() {
        when(client.processarPagamento(anyString(), any(), anyString()))
                .thenReturn(Map.of("aprovado", false, "transacaoId", "CC-XYZ999", "mensagem", "Pagamento recusado"));

        PaymentResult result = adapter.processarPagamento("PED-002", new BigDecimal("200.00"), "CARTAO_CREDITO");

        assertFalse(result.isAprovado());
        assertEquals("CC-XYZ999", result.getTransacaoId());
    }

    @Test
    @DisplayName("Deve lançar exceção quando payment-service retornar resposta vazia")
    void deveLancarExcecaoParaRespostaVazia() {
        when(client.processarPagamento(anyString(), any(), anyString())).thenReturn(null);

        assertThrows(RuntimeException.class,
                () -> adapter.processarPagamento("PED-003", new BigDecimal("30.00"), "PIX"));
    }

    @Test
    @DisplayName("Deve lançar exceção quando payment-service estiver indisponível")
    void deveLancarExcecaoQuandoPaymentServiceIndisponivel() {
        when(client.processarPagamento(anyString(), any(), anyString()))
                .thenThrow(new RuntimeException("Connection refused"));

        assertThrows(RuntimeException.class,
                () -> adapter.processarPagamento("PED-004", new BigDecimal("80.00"), "DINHEIRO"));
    }

    @Test
    @DisplayName("Deve repassar os dados corretos ao client")
    void deveRepassarDadosCorretosAoClient() {
        when(client.processarPagamento(anyString(), any(), anyString()))
                .thenReturn(Map.of("aprovado", true, "transacaoId", "T1", "mensagem", "ok"));

        adapter.processarPagamento("PED-005", new BigDecimal("60.00"), "PIX");

        verify(client).processarPagamento("PED-005", new BigDecimal("60.00"), "PIX");
    }
}
