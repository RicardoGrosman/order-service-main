package com.delivery.orderservice.controller;

import com.delivery.orderservice.decorator.DecoratorRegistry;
import com.delivery.orderservice.model.Order;
import com.delivery.orderservice.model.OrderStatus;
import com.delivery.orderservice.model.OrderType;
import com.delivery.orderservice.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
@DisplayName("OrderController - Testes de integração HTTP (MockMvc)")
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    @MockBean
    private DecoratorRegistry decoratorRegistry;

    private Order criarPedidoMock() {
        Order order = new Order();
        order.setId("ABC12345");
        order.setClienteNome("João Silva");
        order.setTipo(OrderType.DELIVERY);
        order.setEndereco("Rua das Flores, 123");
        order.setStatus(OrderStatus.PENDENTE);
        order.setTotal(new BigDecimal("50.00"));
        return order;
    }

    @Test
    @DisplayName("POST /api/pedidos - Deve criar pedido e retornar 201")
    void deveCriarPedido() throws Exception {
        when(orderService.criarPedido(any())).thenReturn(criarPedidoMock());

        String body = """
                {
                  "clienteNome": "João Silva",
                  "tipo": "DELIVERY",
                  "endereco": "Rua das Flores, 123",
                  "itens": [
                    { "nome": "Pizza", "quantidade": 1, "precoUnitario": 35.00, "extras": [] }
                  ]
                }
                """;

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("ABC12345"))
                .andExpect(jsonPath("$.status").value("PENDENTE"));
    }

    @Test
    @DisplayName("POST /api/pedidos - Sem itens deve retornar 400")
    void deveRetornar400SemItens() throws Exception {
        String body = """
                {
                  "clienteNome": "João Silva",
                  "tipo": "DELIVERY",
                  "endereco": "Rua das Flores, 123",
                  "itens": []
                }
                """;

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/pedidos - Deve listar pedidos")
    void deveListarPedidos() throws Exception {
        when(orderService.listarPedidos()).thenReturn(List.of(criarPedidoMock()));

        mockMvc.perform(get("/api/pedidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("ABC12345"));
    }

    @Test
    @DisplayName("GET /api/pedidos/{id} - Deve buscar pedido existente")
    void deveBuscarPedidoExistente() throws Exception {
        when(orderService.buscarPorId("ABC12345")).thenReturn(Optional.of(criarPedidoMock()));

        mockMvc.perform(get("/api/pedidos/ABC12345"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("ABC12345"));
    }

    @Test
    @DisplayName("GET /api/pedidos/{id} - Deve retornar 404 para pedido inexistente")
    void deveRetornar404ParaPedidoInexistente() throws Exception {
        when(orderService.buscarPorId("INEXISTENTE")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/pedidos/INEXISTENTE"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/pedidos/{id}/pagar - Deve pagar pedido")
    void devePagarPedido() throws Exception {
        Order pago = criarPedidoMock();
        pago.setStatus(OrderStatus.PAGO);
        pago.setFormaPagamento("PIX");

        when(orderService.pagarPedido(eq("ABC12345"), eq("PIX"))).thenReturn(pago);

        mockMvc.perform(post("/api/pedidos/ABC12345/pagar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"formaPagamento\": \"PIX\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAGO"));
    }

    @Test
    @DisplayName("PATCH /api/pedidos/{id}/status - Deve atualizar status")
    void deveAtualizarStatus() throws Exception {
        Order atualizado = criarPedidoMock();
        atualizado.setStatus(OrderStatus.EM_PREPARO);

        when(orderService.atualizarStatus(eq("ABC12345"), eq(OrderStatus.EM_PREPARO))).thenReturn(atualizado);

        mockMvc.perform(patch("/api/pedidos/ABC12345/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"EM_PREPARO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EM_PREPARO"));
    }

    @Test
    @DisplayName("DELETE /api/pedidos/{id} - Deve cancelar pedido")
    void deveCancelarPedido() throws Exception {
        doNothing().when(orderService).cancelarPedido("ABC12345");

        mockMvc.perform(delete("/api/pedidos/ABC12345"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem").value("Pedido ABC12345 cancelado com sucesso"));
    }

    @Test
    @DisplayName("GET /api/pedidos/extras - Deve listar extras disponíveis")
    void deveListarExtras() throws Exception {
        when(decoratorRegistry.getExtrasDisponiveis())
                .thenReturn(List.of("MOLHO_ESPECIAL", "PORCAO_EXTRA", "EMBALAGEM_PRESENTE"));

        mockMvc.perform(get("/api/pedidos/extras"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }
}
