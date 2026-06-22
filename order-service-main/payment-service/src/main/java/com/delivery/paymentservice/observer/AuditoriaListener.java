package com.delivery.paymentservice.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * PADRÃO OBSERVER - Listener de Auditoria
 * Registra todos os eventos de pagamento para fins de auditoria.
 */
@Component
public class AuditoriaListener {

    private static final Logger log = LoggerFactory.getLogger(AuditoriaListener.class);

    @EventListener
    public void onPaymentEvent(PaymentEvent event) {
        log.info("[AUDITORIA] Evento={} | Pedido={} | Forma={} | Valor=R${} | Transação={} | Aprovado={}",
                event.getTipoEvento(),
                event.getResponse().getPedidoId(),
                event.getResponse().getFormaPagamento(),
                event.getResponse().getValorCobrado(),
                event.getResponse().getTransacaoId(),
                event.getResponse().isAprovado());
    }
}
