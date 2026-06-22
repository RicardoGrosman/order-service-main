package com.delivery.paymentservice.strategy;

import com.delivery.paymentservice.dto.PaymentRequest;
import com.delivery.paymentservice.dto.PaymentResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Strategy - Formas de Pagamento")
class PaymentStrategyTest {

    private PaymentStrategyRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new PaymentStrategyRegistry(List.of(
                new PixStrategy(),
                new CartaoCreditoStrategy(),
                new CartaoDebitoStrategy(),
                new DinheiroStrategy()
        ));
    }

    private PaymentRequest criarRequest(String forma) {
        PaymentRequest request = new PaymentRequest();
        request.setPedidoId("PEDIDO-001");
        request.setValor(new BigDecimal("100.00"));
        request.setFormaPagamento(forma);
        return request;
    }

    @Test
    @DisplayName("PIX deve aprovar sem taxa")
    void pixDeveAprovarSemTaxa() {
        PaymentResponse response = registry.getStrategy("PIX").processar(criarRequest("PIX"));

        assertTrue(response.isAprovado());
        assertEquals(new BigDecimal("100.00"), response.getValorCobrado());
        assertEquals("PIX", response.getFormaPagamento());
        assertTrue(response.getTransacaoId().startsWith("PIX-"));
    }

    @Test
    @DisplayName("Cartão de crédito deve aplicar taxa de 2.99%")
    void cartaoCreditoDeveAplicarTaxa() {
        PaymentResponse response = registry.getStrategy("CARTAO_CREDITO").processar(criarRequest("CARTAO_CREDITO"));

        assertTrue(response.isAprovado());
        // 100.00 + 2.99% = 102.99
        assertEquals(new BigDecimal("102.99"), response.getValorCobrado());
        assertTrue(response.getTransacaoId().startsWith("CC-"));
    }

    @Test
    @DisplayName("Cartão de débito deve aplicar taxa de 1.5%")
    void cartaoDebitoDeveAplicarTaxa() {
        PaymentResponse response = registry.getStrategy("CARTAO_DEBITO").processar(criarRequest("CARTAO_DEBITO"));

        assertTrue(response.isAprovado());
        // 100.00 + 1.5% = 101.50
        assertEquals(new BigDecimal("101.50"), response.getValorCobrado());
        assertTrue(response.getTransacaoId().startsWith("CD-"));
    }

    @Test
    @DisplayName("Dinheiro deve registrar sem taxa")
    void dinheiroDeveRegistrarSemTaxa() {
        PaymentResponse response = registry.getStrategy("DINHEIRO").processar(criarRequest("DINHEIRO"));

        assertTrue(response.isAprovado());
        assertEquals(new BigDecimal("100.00"), response.getValorCobrado());
        assertTrue(response.getTransacaoId().startsWith("DIN-"));
    }

    @Test
    @DisplayName("Forma de pagamento inválida deve lançar exceção")
    void formaInvalidaDeveLancarExcecao() {
        assertThrows(IllegalArgumentException.class,
                () -> registry.getStrategy("BITCOIN"));
    }

    @Test
    @DisplayName("Registry deve conter todas as formas cadastradas")
    void registryDeveConterTodasAsFormas() {
        List<String> formas = registry.getFormasDisponiveis();
        assertTrue(formas.contains("PIX"));
        assertTrue(formas.contains("CARTAO_CREDITO"));
        assertTrue(formas.contains("CARTAO_DEBITO"));
        assertTrue(formas.contains("DINHEIRO"));
    }

    @Test
    @DisplayName("Registry deve aceitar forma em minúsculas")
    void deveAceitarMinusculas() {
        assertDoesNotThrow(() -> registry.getStrategy("pix"));
    }
}
