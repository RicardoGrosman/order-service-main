package com.delivery.orderservice.adapter;

public class PaymentResult {

    private final boolean aprovado;
    private final String transacaoId;
    private final String mensagem;

    public PaymentResult(boolean aprovado, String transacaoId, String mensagem) {
        this.aprovado = aprovado;
        this.transacaoId = transacaoId;
        this.mensagem = mensagem;
    }

    public boolean isAprovado() { return aprovado; }
    public String getTransacaoId() { return transacaoId; }
    public String getMensagem() { return mensagem; }
}
