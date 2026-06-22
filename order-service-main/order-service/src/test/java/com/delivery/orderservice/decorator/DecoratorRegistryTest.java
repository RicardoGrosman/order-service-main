package com.delivery.orderservice.decorator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Decorator - Aplicação dinâmica de extras")
class DecoratorRegistryTest {

    private DecoratorRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new DecoratorRegistry();
    }

    @Test
    @DisplayName("Item sem extras deve manter preço original")
    void itemSemExtras() {
        OrderItemComponent item = new BaseOrderItem("Pizza", new BigDecimal("30.00"));
        OrderItemComponent resultado = registry.aplicarExtras(item, List.of());

        assertEquals(new BigDecimal("30.00"), resultado.getPreco());
        assertEquals("Pizza", resultado.getDescricao());
    }

    @Test
    @DisplayName("Deve adicionar embalagem presente (+R$5)")
    void deveAdicionarEmbalagemPresente() {
        OrderItemComponent item = new BaseOrderItem("Pizza", new BigDecimal("30.00"));
        OrderItemComponent resultado = registry.aplicarExtras(item, List.of("EMBALAGEM_PRESENTE"));

        assertEquals(new BigDecimal("35.00"), resultado.getPreco());
        assertTrue(resultado.getDescricao().contains("Embalagem Presente"));
    }

    @Test
    @DisplayName("Deve adicionar molho especial (+R$3.50)")
    void deveAdicionarMolhoEspecial() {
        OrderItemComponent item = new BaseOrderItem("Hambúrguer", new BigDecimal("25.00"));
        OrderItemComponent resultado = registry.aplicarExtras(item, List.of("MOLHO_ESPECIAL"));

        assertEquals(new BigDecimal("28.50"), resultado.getPreco());
        assertTrue(resultado.getDescricao().contains("Molho Especial"));
    }

    @Test
    @DisplayName("Deve aplicar múltiplos extras cumulativamente")
    void deveAplicarMultiplosExtras() {
        OrderItemComponent item = new BaseOrderItem("Pizza", new BigDecimal("30.00"));
        OrderItemComponent resultado = registry.aplicarExtras(item,
                List.of("EMBALAGEM_PRESENTE", "MOLHO_ESPECIAL"));

        // 30 + 5 (embalagem) + 3.50 (molho) = 38.50
        assertEquals(new BigDecimal("38.50"), resultado.getPreco());
        assertTrue(resultado.getDescricao().contains("Embalagem Presente"));
        assertTrue(resultado.getDescricao().contains("Molho Especial"));
    }

    @Test
    @DisplayName("Deve ignorar extra desconhecido sem erro")
    void deveIgnorarExtraDesconhecido() {
        OrderItemComponent item = new BaseOrderItem("Pizza", new BigDecimal("30.00"));
        OrderItemComponent resultado = registry.aplicarExtras(item, List.of("EXTRA_INEXISTENTE"));

        assertEquals(new BigDecimal("30.00"), resultado.getPreco());
    }

    @Test
    @DisplayName("Null extras não deve causar erro")
    void nullExtrasNaoDeveCausarErro() {
        OrderItemComponent item = new BaseOrderItem("Pizza", new BigDecimal("30.00"));
        OrderItemComponent resultado = registry.aplicarExtras(item, null);

        assertEquals(new BigDecimal("30.00"), resultado.getPreco());
    }
}
