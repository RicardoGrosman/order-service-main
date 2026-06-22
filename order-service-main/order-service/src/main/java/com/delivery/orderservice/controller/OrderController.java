package com.delivery.orderservice.controller;

import com.delivery.orderservice.decorator.DecoratorRegistry;
import com.delivery.orderservice.dto.OrderRequest;
import com.delivery.orderservice.dto.PagamentoRequest;
import com.delivery.orderservice.exception.OrderNotFoundException;
import com.delivery.orderservice.model.Order;
import com.delivery.orderservice.model.OrderStatus;
import com.delivery.orderservice.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "API de gerenciamento de pedidos do delivery")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;
    private final DecoratorRegistry decoratorRegistry;

    public OrderController(OrderService orderService, DecoratorRegistry decoratorRegistry) {
        this.orderService = orderService;
        this.decoratorRegistry = decoratorRegistry;
    }

    @PostMapping
    @Operation(summary = "Criar pedido", description = "Cria um novo pedido com status PENDENTE, aplicando Chain of Responsibility, Factory e Decorator")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pedido criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos (sem itens, sem nome, etc.)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(
                            value = "{\"timestamp\":\"2026-06-21T10:00:00\",\"status\":400,\"erro\":\"Bad Request\",\"mensagem\":\"itens: Pedido deve conter ao menos um item\"}")))
    })
    public ResponseEntity<Order> criarPedido(@Valid @RequestBody OrderRequest request) {
        log.info("POST /api/pedidos - Novo pedido de {}", request.getClienteNome());
        Order order = orderService.criarPedido(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @GetMapping
    @Operation(summary = "Listar pedidos", description = "Retorna todos os pedidos")
    @ApiResponse(responseCode = "200", description = "Lista de pedidos retornada com sucesso")
    public ResponseEntity<List<Order>> listarPedidos() {
        log.info("GET /api/pedidos");
        return ResponseEntity.ok(orderService.listarPedidos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pedido", description = "Busca um pedido pelo ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
            @ApiResponse(responseCode = "404", description = "Pedido não encontrado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(
                            value = "{\"timestamp\":\"2026-06-21T10:00:00\",\"status\":404,\"erro\":\"Not Found\",\"mensagem\":\"Pedido não encontrado para o id: ABC12345\"}")))
    })
    public ResponseEntity<Order> buscarPedido(@PathVariable String id) {
        log.info("GET /api/pedidos/{}", id);
        return orderService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Atualizar status", description = "Atualiza o status de um pedido (EM_PREPARO, SAIU_PARA_ENTREGA, ENTREGUE, etc.)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Pedido não encontrado ou status inválido")
    })
    public ResponseEntity<Order> atualizarStatus(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        log.info("PATCH /api/pedidos/{}/status", id);
        String novoStatus = body.get("status");
        OrderStatus status = OrderStatus.valueOf(novoStatus.toUpperCase());
        Order order = orderService.atualizarStatus(id, status);
        return ResponseEntity.ok(order);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar pedido", description = "Cancela um pedido existente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido cancelado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Pedido não encontrado")
    })
    public ResponseEntity<Map<String, String>> cancelarPedido(@PathVariable String id) {
        log.info("DELETE /api/pedidos/{}", id);
        orderService.cancelarPedido(id);
        return ResponseEntity.ok(Map.of("mensagem", "Pedido " + id + " cancelado com sucesso"));
    }

    @PostMapping("/{id}/pagar")
    @Operation(summary = "Pagar pedido", description = "Processa o pagamento de um pedido pendente via payment-service (Adapter), usando a Strategy correspondente à forma de pagamento")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pagamento processado e pedido atualizado para PAGO"),
            @ApiResponse(responseCode = "400", description = "Forma de pagamento inválida",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(
                            value = "{\"timestamp\":\"2026-06-21T10:00:00\",\"status\":400,\"erro\":\"Bad Request\",\"mensagem\":\"Forma de pagamento inválida: BITCOIN\"}"))),
            @ApiResponse(responseCode = "422", description = "Pedido já foi pago ou não está pendente",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(
                            value = "{\"timestamp\":\"2026-06-21T10:00:00\",\"status\":422,\"erro\":\"Unprocessable Entity\",\"mensagem\":\"Pedido ABC12345 não está pendente. Status atual: PAGO\"}")))
    })
    public ResponseEntity<Order> pagarPedido(
            @PathVariable String id,
            @Valid @RequestBody PagamentoRequest request) {
        log.info("POST /api/pedidos/{}/pagar - Forma: {}", id, request.getFormaPagamento());
        Order order = orderService.pagarPedido(id, request.getFormaPagamento());
        return ResponseEntity.ok(order);
    }

    @GetMapping("/extras")
    @Operation(summary = "Listar extras", description = "Retorna os extras disponíveis (decoradores registrados dinamicamente)")
    @ApiResponse(responseCode = "200", description = "Lista de extras retornada com sucesso")
    public ResponseEntity<List<String>> listarExtras() {
        log.info("GET /api/pedidos/extras");
        return ResponseEntity.ok(decoratorRegistry.getExtrasDisponiveis());
    }
}
