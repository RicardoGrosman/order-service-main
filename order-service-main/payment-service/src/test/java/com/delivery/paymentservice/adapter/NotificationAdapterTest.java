package com.delivery.paymentservice.adapter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.*;

@DisplayName("NotificationAdapter - Adapter REST (best-effort)")
class NotificationAdapterTest {

    @Test
    @DisplayName("Deve montar o payload e delegar ao client")
    void deveDelegarAoClient() {
        NotificationServiceClient client = mock(NotificationServiceClient.class);
        NotificationAdapter adapter = new NotificationAdapter(client);

        adapter.notificar("EMAIL", "PED-001", "Pagamento aprovado", "Conteúdo", "PAGAMENTO", "PED-001");

        verify(client).enviarNotificacao(anyMap());
    }

    @Test
    @DisplayName("Falha do notification-service não deve propagar (best-effort)")
    void falhaNaoPropaga() {
        NotificationServiceClient client = mock(NotificationServiceClient.class);
        doThrow(new RuntimeException("notification-service indisponível"))
                .when(client).enviarNotificacao(any());
        NotificationAdapter adapter = new NotificationAdapter(client);

        assertDoesNotThrow(() ->
                adapter.notificar("SMS", "PED-001", "Pagamento recusado", "Conteúdo", "PAGAMENTO", "PED-001"));
    }
}
