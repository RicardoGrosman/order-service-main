package com.delivery.paymentservice.service;

import com.delivery.paymentservice.dto.PaymentRequest;
import com.delivery.paymentservice.dto.PaymentResponse;
import com.delivery.paymentservice.observer.PaymentEventPublisher;
import com.delivery.paymentservice.strategy.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("PaymentService - Orquestração de pagamentos")
class PaymentServiceTest {

    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        PaymentStrategyRegistry registry = new PaymentStrategyRegistry(List.of(
                new PixStrategy(),
                new CartaoCreditoStrategy(),
                new CartaoDebitoStrategy(),
                new DinheiroStrategy()
        ));
        ApplicationEventPublisher mockPublisher = mock(ApplicationEventPublisher.class);
        PaymentEventPublisher eventPublisher = new PaymentEventPublisher(mockPublisher);
        paymentService = new PaymentService(registry, eventPublisher);
    }

    private PaymentRequest criarRequest(String pedidoId, BigDecimal valor, String forma) {
        PaymentRequest request = new PaymentRequest();
        request.setPedidoId(pedidoId);
        request.setValor(valor);
        request.setFormaPagamento(forma);
        return request;
    }

    @Test
    @DisplayName("Deve processar pagamento PIX com sucesso")
    void deveProcessarPagamentoPix() {
        PaymentRequest request = criarRequest("PED-001", new BigDecimal("50.00"), "PIX");
        PaymentResponse response = paymentService.processarPagamento(request);

        assertTrue(response.isAprovado());
        assertEquals("PED-001", response.getPedidoId());
        assertNotNull(response.getTransacaoId());
        assertNotNull(response.getProcessadoEm());
    }

    @Test
    @DisplayName("Deve armazenar pagamento e recuperar por transação")
    void deveArmazenarERecuperarPagamento() {
        PaymentRequest request = criarRequest("PED-002", new BigDecimal("80.00"), "DINHEIRO");
        PaymentResponse response = paymentService.processarPagamento(request);

        assertTrue(paymentService.buscarPorTransacao(response.getTransacaoId()).isPresent());
    }

    @Test
    @DisplayName("Deve retornar vazio para transação inexistente")
    void deveRetornarVazioParaTransacaoInexistente() {
        assertTrue(paymentService.buscarPorTransacao("INEXISTENTE").isEmpty());
    }

    @Test
    @DisplayName("Deve listar todos os pagamentos processados")
    void deveListarPagamentos() {
        paymentService.processarPagamento(criarRequest("PED-003", new BigDecimal("30.00"), "PIX"));
        paymentService.processarPagamento(criarRequest("PED-004", new BigDecimal("45.00"), "DINHEIRO"));

        assertEquals(2, paymentService.listarPagamentos().size());
    }

    @Test
    @DisplayName("Deve listar formas de pagamento disponíveis")
    void deveListarFormasDisponiveis() {
        List<String> formas = paymentService.listarFormasDisponiveis();
        assertFalse(formas.isEmpty());
        assertTrue(formas.contains("PIX"));
    }
}
