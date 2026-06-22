package com.delivery.notificationservice.controller;

import com.delivery.notificationservice.model.Notification;
import com.delivery.notificationservice.model.NotificationChannel;
import com.delivery.notificationservice.service.NotificationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
@DisplayName("NotificationController - Testes de integração HTTP (MockMvc)")
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationService notificationService;

    private Notification criarMock() {
        Notification n = Notification.builder()
                .canal(NotificationChannel.EMAIL)
                .destinatario("João")
                .assunto("Pedido recebido")
                .conteudo("Seu pedido foi recebido")
                .referencia("PEDIDO", "ABC12345")
                .build();
        n.marcarEnviada("E-mail enviado com sucesso");
        return n;
    }

    @Test
    @DisplayName("POST /api/notificacoes - Deve enviar notificação e retornar 201")
    void deveEnviarNotificacao() throws Exception {
        when(notificationService.enviar(any())).thenReturn(criarMock());

        String body = """
                {
                  "canal": "EMAIL",
                  "destinatario": "João",
                  "assunto": "Pedido recebido",
                  "conteudo": "Seu pedido foi recebido"
                }
                """;

        mockMvc.perform(post("/api/notificacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.canal").value("EMAIL"))
                .andExpect(jsonPath("$.status").value("ENVIADA"));
    }

    @Test
    @DisplayName("POST /api/notificacoes - Sem conteúdo deve retornar 400")
    void deveRetornar400SemConteudo() throws Exception {
        String body = """
                {
                  "canal": "EMAIL",
                  "destinatario": "João"
                }
                """;

        mockMvc.perform(post("/api/notificacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/notificacoes - Deve listar notificações")
    void deveListar() throws Exception {
        when(notificationService.listar()).thenReturn(List.of(criarMock()));

        mockMvc.perform(get("/api/notificacoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("GET /api/notificacoes/{id} - Deve retornar 404 para id inexistente")
    void deveRetornar404() throws Exception {
        when(notificationService.buscarPorId(eq("INEXISTENTE"))).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/notificacoes/INEXISTENTE"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/notificacoes/canais - Deve listar canais disponíveis")
    void deveListarCanais() throws Exception {
        when(notificationService.listarCanais())
                .thenReturn(List.of(NotificationChannel.EMAIL, NotificationChannel.SMS, NotificationChannel.PUSH));

        mockMvc.perform(get("/api/notificacoes/canais"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }
}
