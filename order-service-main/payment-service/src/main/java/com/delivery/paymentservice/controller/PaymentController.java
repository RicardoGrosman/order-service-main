package com.delivery.paymentservice.controller;

import com.delivery.paymentservice.dto.PaymentRequest;
import com.delivery.paymentservice.dto.PaymentResponse;
import com.delivery.paymentservice.exception.PaymentNotFoundException;
import com.delivery.paymentservice.service.PaymentService;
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

@RestController
@RequestMapping("/api/pagamentos")
@Tag(name = "Pagamentos", description = "API de processamento de pagamentos do delivery")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @Operation(summary = "Processar pagamento", description = "Processa o pagamento usando a Strategy correspondente à forma de pagamento (PIX, Cartão de Crédito, Cartão de Débito ou Dinheiro)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pagamento processado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Forma de pagamento inválida ou dados ausentes",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(
                            value = "{\"timestamp\":\"2026-06-21T10:00:00\",\"status\":400,\"erro\":\"Bad Request\",\"mensagem\":\"Forma de pagamento inválida: BITCOIN. Formas válidas: [PIX, CARTAO_CREDITO, CARTAO_DEBITO, DINHEIRO]\"}")))
    })
    public ResponseEntity<PaymentResponse> processarPagamento(@Valid @RequestBody PaymentRequest request) {
        log.info("POST /api/pagamentos - Pedido: {} | Forma: {}", request.getPedidoId(), request.getFormaPagamento());
        PaymentResponse response = paymentService.processarPagamento(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Listar pagamentos", description = "Retorna todos os pagamentos processados")
    @ApiResponse(responseCode = "200", description = "Lista de pagamentos retornada com sucesso")
    public ResponseEntity<List<PaymentResponse>> listarPagamentos() {
        log.info("GET /api/pagamentos");
        return ResponseEntity.ok(paymentService.listarPagamentos());
    }

    @GetMapping("/{transacaoId}")
    @Operation(summary = "Buscar pagamento", description = "Busca um pagamento pelo ID da transação")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pagamento encontrado"),
            @ApiResponse(responseCode = "404", description = "Pagamento não encontrado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(
                            value = "{\"timestamp\":\"2026-06-21T10:00:00\",\"status\":404,\"erro\":\"Not Found\",\"mensagem\":\"Pagamento não encontrado para a transação: PIX-ABC123\"}")))
    })
    public ResponseEntity<PaymentResponse> buscarPagamento(@PathVariable String transacaoId) {
        log.info("GET /api/pagamentos/{}", transacaoId);
        return paymentService.buscarPorTransacao(transacaoId)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new PaymentNotFoundException(transacaoId));
    }

    @GetMapping("/formas")
    @Operation(summary = "Listar formas de pagamento", description = "Retorna as formas de pagamento disponíveis (Strategies registradas dinamicamente)")
    @ApiResponse(responseCode = "200", description = "Lista de formas de pagamento retornada com sucesso")
    public ResponseEntity<List<String>> listarFormas() {
        log.info("GET /api/pagamentos/formas");
        return ResponseEntity.ok(paymentService.listarFormasDisponiveis());
    }
}
