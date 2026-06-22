package com.delivery.orderservice.chain;

import com.delivery.orderservice.dto.OrderItemRequest;
import com.delivery.orderservice.dto.OrderRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Chain of Responsibility - Validação de pedidos")
class OrderValidatorChainTest {

    private OrderValidator chain;

    @BeforeEach
    void setUp() {
        ItensValidator itens = new ItensValidator();
        EnderecoValidator endereco = new EnderecoValidator();
        itens.setNext(endereco);
        chain = itens;
    }

    private OrderRequest criarRequestValido() {
        OrderRequest request = new OrderRequest();
        request.setClienteNome("João Silva");
        request.setTipo("DELIVERY");
        request.setEndereco("Rua das Flores, 123 - Centro");

        OrderItemRequest item = new OrderItemRequest();
        item.setNome("Pizza Margherita");
        item.setQuantidade(1);
        item.setPrecoUnitario(new BigDecimal("35.00"));
        request.setItens(List.of(item));

        return request;
    }

    @Test
    @DisplayName("Pedido válido deve passar por toda a cadeia")
    void pedidoValidoDevePassar() {
        assertDoesNotThrow(() -> chain.validar(criarRequestValido()));
    }

    @Test
    @DisplayName("Deve falhar se não houver itens")
    void deveFalharSemItens() {
        OrderRequest request = criarRequestValido();
        request.setItens(List.of());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class, () -> chain.validar(request));
        assertTrue(ex.getMessage().contains("ao menos um item"));
    }

    @Test
    @DisplayName("Deve falhar se DELIVERY sem endereço")
    void deveFalharDeliverySemEndereco() {
        OrderRequest request = criarRequestValido();
        request.setEndereco("");

        assertThrows(IllegalArgumentException.class, () -> chain.validar(request));
    }

    @Test
    @DisplayName("RETIRADA não exige endereço")
    void retiradaNaoExigeEndereco() {
        OrderRequest request = criarRequestValido();
        request.setTipo("RETIRADA");
        request.setEndereco(null);

        assertDoesNotThrow(() -> chain.validar(request));
    }

    @Test
    @DisplayName("Deve falhar com preço unitário zero")
    void deveFalharPrecoZero() {
        OrderRequest request = criarRequestValido();
        OrderItemRequest item = new OrderItemRequest();
        item.setNome("Item");
        item.setQuantidade(1);
        item.setPrecoUnitario(BigDecimal.ZERO);
        request.setItens(List.of(item));

        assertThrows(IllegalArgumentException.class, () -> chain.validar(request));
    }
}
