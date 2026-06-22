package com.delivery.notificationservice.channel;

import com.delivery.notificationservice.model.NotificationChannel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ChannelRegistry - Seleção de canal (Strategy/Registry)")
class ChannelRegistryTest {

    private ChannelRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new ChannelRegistry(List.of(new EmailChannel(), new SmsChannel(), new PushChannel()));
    }

    @Test
    @DisplayName("Deve retornar o sender correto para cada canal")
    void deveRetornarSenderPorCanal() {
        assertEquals(NotificationChannel.EMAIL, registry.getSender(NotificationChannel.EMAIL).getCanal());
        assertEquals(NotificationChannel.SMS, registry.getSender(NotificationChannel.SMS).getCanal());
        assertEquals(NotificationChannel.PUSH, registry.getSender(NotificationChannel.PUSH).getCanal());
    }

    @Test
    @DisplayName("Deve listar todos os canais disponíveis")
    void deveListarCanais() {
        List<NotificationChannel> canais = registry.getCanaisDisponiveis();
        assertEquals(3, canais.size());
        assertTrue(canais.contains(NotificationChannel.EMAIL));
        assertTrue(canais.contains(NotificationChannel.SMS));
        assertTrue(canais.contains(NotificationChannel.PUSH));
    }

    @Test
    @DisplayName("Deve lançar erro ao pedir canal não registrado")
    void deveLancarErroCanalNaoRegistrado() {
        ChannelRegistry parcial = new ChannelRegistry(List.of(new EmailChannel()));
        assertThrows(IllegalArgumentException.class, () -> parcial.getSender(NotificationChannel.SMS));
    }
}
