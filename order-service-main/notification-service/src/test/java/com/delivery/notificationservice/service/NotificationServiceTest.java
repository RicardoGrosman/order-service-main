package com.delivery.notificationservice.service;

import com.delivery.notificationservice.channel.ChannelRegistry;
import com.delivery.notificationservice.channel.EmailChannel;
import com.delivery.notificationservice.channel.PushChannel;
import com.delivery.notificationservice.channel.SmsChannel;
import com.delivery.notificationservice.dto.NotificationRequest;
import com.delivery.notificationservice.facade.NotificationFacade;
import com.delivery.notificationservice.model.Notification;
import com.delivery.notificationservice.observer.NotificationEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

@DisplayName("NotificationService - Armazenamento e consulta")
class NotificationServiceTest {

    private NotificationService service;

    @BeforeEach
    void setUp() {
        ChannelRegistry registry = new ChannelRegistry(List.of(
                new EmailChannel(), new SmsChannel(), new PushChannel()));
        NotificationEventPublisher publisher = new NotificationEventPublisher(mock(ApplicationEventPublisher.class));
        NotificationFacade facade = new NotificationFacade(registry, publisher);
        service = new NotificationService(facade, registry);
    }

    private NotificationRequest request(String canal) {
        NotificationRequest r = new NotificationRequest();
        r.setCanal(canal);
        r.setDestinatario("João");
        r.setConteudo("Mensagem de teste");
        return r;
    }

    @Test
    @DisplayName("Deve armazenar e recuperar notificação por ID")
    void deveArmazenarERecuperar() {
        Notification n = service.enviar(request("EMAIL"));
        assertTrue(service.buscarPorId(n.getId()).isPresent());
    }

    @Test
    @DisplayName("Deve listar todas as notificações processadas")
    void deveListar() {
        service.enviar(request("EMAIL"));
        service.enviar(request("SMS"));
        assertEquals(2, service.listar().size());
    }

    @Test
    @DisplayName("Deve retornar vazio para ID inexistente")
    void deveRetornarVazioParaIdInexistente() {
        assertTrue(service.buscarPorId("INEXISTENTE").isEmpty());
    }

    @Test
    @DisplayName("Deve listar os canais disponíveis")
    void deveListarCanais() {
        assertEquals(3, service.listarCanais().size());
    }
}
