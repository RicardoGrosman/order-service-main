package com.delivery.paymentservice.observer;

import com.delivery.paymentservice.dto.PaymentResponse;

/**
 * PADRÃO OBSERVER - Evento de Pagamento
 * Encapsula os dados do evento publicado quando um pagamento é processado.
 */
public class PaymentEvent {

    public enum TipoEvento {
        PAGAMENTO_APROVADO,
        PAGAMENTO_RECUSADO
    }

    private final PaymentResponse response;
    private final TipoEvento tipoEvento;

    public PaymentEvent(PaymentResponse response, TipoEvento tipoEvento) {
        this.response = response;
        this.tipoEvento = tipoEvento;
    }

    public PaymentResponse getResponse() { return response; }
    public TipoEvento getTipoEvento() { return tipoEvento; }
}
