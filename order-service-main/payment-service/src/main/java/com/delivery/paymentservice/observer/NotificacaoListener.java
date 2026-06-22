package com.delivery.paymentservice.observer;

import com.delivery.paymentservice.adapter.NotificationGateway;
import com.delivery.paymentservice.dto.PaymentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * PADRÃO OBSERVER - Listener de Notificação
 * Reage ao resultado do pagamento e, além de registrar o log, despacha a
 * notificação ao notification-service via {@link NotificationGateway} (PADRÃO ADAPTER).
 */
@Component
public class NotificacaoListener {

    private static final Logger log = LoggerFactory.getLogger(NotificacaoListener.class);

    private final NotificationGateway notificationGateway;

    public NotificacaoListener(NotificationGateway notificationGateway) {
        this.notificationGateway = notificationGateway;
    }

    @EventListener
    public void onPaymentEvent(PaymentEvent event) {
        PaymentResponse response = event.getResponse();
        switch (event.getTipoEvento()) {
            case PAGAMENTO_APROVADO -> {
                log.info("[NOTIFICAÇÃO] Pagamento do pedido #{} aprovado via {}. Valor: R${}",
                        response.getPedidoId(), response.getFormaPagamento(), response.getValorCobrado());
                notificationGateway.notificar("EMAIL", response.getPedidoId(),
                        "Pagamento aprovado",
                        "Pagamento do pedido #" + response.getPedidoId() + " aprovado via "
                                + response.getFormaPagamento() + ". Valor: R$" + response.getValorCobrado(),
                        "PAGAMENTO", response.getPedidoId());
            }
            case PAGAMENTO_RECUSADO -> {
                log.warn("[NOTIFICAÇÃO] Pagamento do pedido #{} RECUSADO. Motivo: {}",
                        response.getPedidoId(), response.getMensagem());
                notificationGateway.notificar("SMS", response.getPedidoId(),
                        "Pagamento recusado",
                        "Pagamento do pedido #" + response.getPedidoId() + " recusado. Motivo: "
                                + response.getMensagem(),
                        "PAGAMENTO", response.getPedidoId());
            }
        }
    }
}
