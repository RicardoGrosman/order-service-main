package com.delivery.orderservice.observer;

import com.delivery.orderservice.adapter.NotificationGateway;
import com.delivery.orderservice.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * PADRÃO OBSERVER - Listener de Notificação
 * Reage aos eventos de pedido e, além de registrar o log, despacha a notificação
 * ao notification-service através do {@link NotificationGateway} (PADRÃO ADAPTER).
 * Cada tipo de evento usa um canal diferente, exercitando todos os canais.
 */
@Component
public class NotificacaoListener {

    private static final Logger log = LoggerFactory.getLogger(NotificacaoListener.class);

    private final NotificationGateway notificationGateway;

    public NotificacaoListener(NotificationGateway notificationGateway) {
        this.notificationGateway = notificationGateway;
    }

    @EventListener
    public void onOrderEvent(OrderEvent event) {
        Order order = event.getOrder();
        switch (event.getTipoEvento()) {
            case PEDIDO_CRIADO -> {
                log.info("[NOTIFICAÇÃO] Olá {}, seu pedido #{} foi recebido! Total: R${}",
                        order.getClienteNome(), order.getId(), order.getTotal());
                notificationGateway.notificar("EMAIL", order.getClienteNome(),
                        "Pedido recebido",
                        "Olá " + order.getClienteNome() + ", seu pedido #" + order.getId()
                                + " foi recebido! Total: R$" + order.getTotal(),
                        "PEDIDO", order.getId());
            }
            case PEDIDO_ATUALIZADO -> {
                log.info("[NOTIFICAÇÃO] Pedido #{} atualizado para: {}",
                        order.getId(), order.getStatus());
                notificationGateway.notificar("SMS", order.getClienteNome(),
                        "Atualização do pedido",
                        "Pedido #" + order.getId() + " atualizado para: " + order.getStatus(),
                        "PEDIDO", order.getId());
            }
            case PEDIDO_CANCELADO -> {
                log.info("[NOTIFICAÇÃO] Pedido #{} foi cancelado.", order.getId());
                notificationGateway.notificar("PUSH", order.getClienteNome(),
                        "Pedido cancelado",
                        "Pedido #" + order.getId() + " foi cancelado.",
                        "PEDIDO", order.getId());
            }
        }
    }
}
