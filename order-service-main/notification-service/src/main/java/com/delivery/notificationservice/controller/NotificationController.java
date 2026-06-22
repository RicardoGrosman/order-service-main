package com.delivery.notificationservice.controller;

import com.delivery.notificationservice.dto.NotificationRequest;
import com.delivery.notificationservice.dto.NotificationResponse;
import com.delivery.notificationservice.exception.NotificationNotFoundException;
import com.delivery.notificationservice.model.Notification;
import com.delivery.notificationservice.model.NotificationChannel;
import com.delivery.notificationservice.service.NotificationService;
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
@RequestMapping("/api/notificacoes")
@Tag(name = "Notificações", description = "API de envio de notificações do delivery (EMAIL, SMS, PUSH)")
public class NotificationController {

    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    @Operation(summary = "Enviar notificação",
            description = "Envia uma notificação pelo canal informado, usando Builder (construção), Strategy/Registry (seleção do canal) e Template Method (envio)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Notificação processada (enviada ou registrada como falha)"),
            @ApiResponse(responseCode = "400", description = "Canal inválido ou dados ausentes",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(
                            value = "{\"timestamp\":\"2026-06-21T10:00:00\",\"status\":400,\"erro\":\"Bad Request\",\"mensagem\":\"Canal de notificação inválido: FAX. Canais válidos: [EMAIL, SMS, PUSH]\"}")))
    })
    public ResponseEntity<NotificationResponse> enviar(@Valid @RequestBody NotificationRequest request) {
        log.info("POST /api/notificacoes - Canal: {} | Destinatario: {}", request.getCanal(), request.getDestinatario());
        Notification notification = notificationService.enviar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(NotificationResponse.from(notification));
    }

    @GetMapping
    @Operation(summary = "Listar notificações", description = "Retorna todas as notificações processadas")
    @ApiResponse(responseCode = "200", description = "Lista de notificações retornada com sucesso")
    public ResponseEntity<List<NotificationResponse>> listar() {
        log.info("GET /api/notificacoes");
        List<NotificationResponse> lista = notificationService.listar().stream()
                .map(NotificationResponse::from)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar notificação", description = "Busca uma notificação pelo ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notificação encontrada"),
            @ApiResponse(responseCode = "404", description = "Notificação não encontrada",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(
                            value = "{\"timestamp\":\"2026-06-21T10:00:00\",\"status\":404,\"erro\":\"Not Found\",\"mensagem\":\"Notificação não encontrada para o id: NOTIF-ABC12345\"}")))
    })
    public ResponseEntity<NotificationResponse> buscar(@PathVariable String id) {
        log.info("GET /api/notificacoes/{}", id);
        return notificationService.buscarPorId(id)
                .map(NotificationResponse::from)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new NotificationNotFoundException(id));
    }

    @GetMapping("/canais")
    @Operation(summary = "Listar canais", description = "Retorna os canais de notificação disponíveis (Strategies registradas dinamicamente)")
    @ApiResponse(responseCode = "200", description = "Lista de canais retornada com sucesso")
    public ResponseEntity<List<NotificationChannel>> listarCanais() {
        log.info("GET /api/notificacoes/canais");
        return ResponseEntity.ok(notificationService.listarCanais());
    }
}
