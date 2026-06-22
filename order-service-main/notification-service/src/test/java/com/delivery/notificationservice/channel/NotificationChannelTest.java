package com.delivery.notificationservice.channel;

import com.delivery.notificationservice.model.Notification;
import com.delivery.notificationservice.model.NotificationChannel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Canais de notificação - Template Method")
class NotificationChannelTest {

    private Notification notificacao(NotificationChannel canal, String destinatario, String conteudo) {
        return Notification.builder()
                .canal(canal)
                .destinatario(destinatario)
                .assunto("Assunto teste")
                .conteudo(conteudo)
                .build();
    }

    @Test
    @DisplayName("EmailChannel deve enviar com sucesso, formatar e registrar a tentativa")
    void emailEnviaComSucesso() {
        EmailChannel email = new EmailChannel();
        Notification n = notificacao(NotificationChannel.EMAIL, "João", "Conteúdo da notificação");

        ResultadoEnvio resultado = email.enviar(n);

        assertTrue(resultado.isSucesso());
        assertEquals(1, n.getTentativas());
        assertTrue(resultado.getMensagemFormatada().contains("Assunto teste"));
        assertTrue(resultado.getMensagemFormatada().contains("João"));
    }

    @Test
    @DisplayName("SmsChannel deve truncar a mensagem para 160 caracteres")
    void smsTruncaMensagem() {
        SmsChannel sms = new SmsChannel();
        Notification n = notificacao(NotificationChannel.SMS, "João", "a".repeat(200));

        ResultadoEnvio resultado = sms.enviar(n);

        assertTrue(resultado.isSucesso());
        assertEquals(160, resultado.getMensagemFormatada().length());
        assertTrue(resultado.getMensagemFormatada().endsWith("..."));
    }

    @Test
    @DisplayName("PushChannel deve enviar com sucesso formatando título + corpo")
    void pushEnviaComSucesso() {
        PushChannel push = new PushChannel();
        Notification n = notificacao(NotificationChannel.PUSH, "João", "Mensagem curta");

        ResultadoEnvio resultado = push.enviar(n);

        assertTrue(resultado.isSucesso());
        assertTrue(resultado.getMensagemFormatada().contains("|"));
    }

    @Test
    @DisplayName("Destinatário em branco deve resultar em falha sem propagar exceção (Template Method trata)")
    void destinatarioEmBrancoResultaFalha() {
        EmailChannel email = new EmailChannel();
        Notification n = notificacao(NotificationChannel.EMAIL, "   ", "Conteúdo");

        ResultadoEnvio resultado = email.enviar(n);

        assertFalse(resultado.isSucesso());
        assertNotNull(resultado.getDetalhe());
        assertTrue(resultado.getDetalhe().toLowerCase().contains("destinat"));
    }
}
