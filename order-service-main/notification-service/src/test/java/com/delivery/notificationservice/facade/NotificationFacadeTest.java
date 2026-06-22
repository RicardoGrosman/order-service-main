package com.delivery.notificationservice.facade;

import com.delivery.notificationservice.channel.ChannelRegistry;
import com.delivery.notificationservice.channel.EmailChannel;
import com.delivery.notificationservice.channel.PushChannel;
import com.delivery.notificationservice.channel.SmsChannel;
import com.delivery.notificationservice.dto.NotificationRequest;
import com.delivery.notificationservice.model.Notification;
import com.delivery.notificationservice.model.NotificationStatus;
import com.delivery.notificationservice.observer.NotificationEvent;
import com.delivery.notificationservice.observer.NotificationEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("NotificationFacade - Orquestração (Builder + Strategy + Template Method + Observer)")
class NotificationFacadeTest {

    private NotificationFacade facade;
    private ApplicationEventPublisher springPublisher;

    @BeforeEach
    void setUp() {
        ChannelRegistry registry = new ChannelRegistry(List.of(
                new EmailChannel(), new SmsChannel(), new PushChannel()));
        springPublisher = mock(ApplicationEventPublisher.class);
        NotificationEventPublisher eventPublisher = new NotificationEventPublisher(springPublisher);
        facade = new NotificationFacade(registry, eventPublisher);
    }

    private NotificationRequest request(String canal, String destinatario) {
        NotificationRequest r = new NotificationRequest();
        r.setCanal(canal);
        r.setDestinatario(destinatario);
        r.setAssunto("Pedido recebido");
        r.setConteudo("Seu pedido foi recebido com sucesso");
        r.setReferenciaTipo("PEDIDO");
        r.setReferenciaId("ABC12345");
        return r;
    }

    @Test
    @DisplayName("Deve enviar com sucesso e publicar NOTIFICACAO_ENVIADA")
    void deveEnviarComSucesso() {
        Notification n = facade.enviar(request("EMAIL", "João"));

        assertEquals(NotificationStatus.ENVIADA, n.getStatus());
        assertNotNull(n.getEnviadaEm());

        ArgumentCaptor<NotificationEvent> captor = ArgumentCaptor.forClass(NotificationEvent.class);
        verify(springPublisher).publishEvent(captor.capture());
        assertEquals(NotificationEvent.TipoEvento.NOTIFICACAO_ENVIADA, captor.getValue().getTipoEvento());
    }

    @Test
    @DisplayName("Deve aceitar canal em minúsculas (case-insensitive)")
    void deveAceitarCanalMinusculo() {
        Notification n = facade.enviar(request("sms", "João"));
        assertEquals(NotificationStatus.ENVIADA, n.getStatus());
    }

    @Test
    @DisplayName("Canal inválido deve lançar IllegalArgumentException")
    void canalInvalidoLancaErro() {
        assertThrows(IllegalArgumentException.class, () -> facade.enviar(request("FAX", "João")));
    }

    @Test
    @DisplayName("Destinatário em branco deve marcar FALHOU e publicar NOTIFICACAO_FALHOU")
    void falhaPublicaEventoDeFalha() {
        Notification n = facade.enviar(request("EMAIL", "   "));

        assertEquals(NotificationStatus.FALHOU, n.getStatus());

        ArgumentCaptor<NotificationEvent> captor = ArgumentCaptor.forClass(NotificationEvent.class);
        verify(springPublisher).publishEvent(captor.capture());
        assertEquals(NotificationEvent.TipoEvento.NOTIFICACAO_FALHOU, captor.getValue().getTipoEvento());
    }
}
