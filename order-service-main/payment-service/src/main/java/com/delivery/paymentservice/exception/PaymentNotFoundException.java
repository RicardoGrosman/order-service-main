package com.delivery.paymentservice.exception;

public class PaymentNotFoundException extends RuntimeException {

    public PaymentNotFoundException(String transacaoId) {
        super("Pagamento não encontrado para a transação: " + transacaoId);
    }
}
