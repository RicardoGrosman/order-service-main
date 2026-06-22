package com.delivery.paymentservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentResponse {

    private final boolean aprovado;
    private final String transacaoId;
    private final String pedidoId;
    private final BigDecimal valorCobrado;
    private final String formaPagamento;
    private final String mensagem;
    private final LocalDateTime processadoEm;

    public PaymentResponse(boolean aprovado, String transacaoId, String pedidoId,
                           BigDecimal valorCobrado, String formaPagamento, String mensagem) {
        this.aprovado = aprovado;
        this.transacaoId = transacaoId;
        this.pedidoId = pedidoId;
        this.valorCobrado = valorCobrado;
        this.formaPagamento = formaPagamento;
        this.mensagem = mensagem;
        this.processadoEm = LocalDateTime.now();
    }

    public boolean isAprovado() { return aprovado; }
    public String getTransacaoId() { return transacaoId; }
    public String getPedidoId() { return pedidoId; }
    public BigDecimal getValorCobrado() { return valorCobrado; }
    public String getFormaPagamento() { return formaPagamento; }
    public String getMensagem() { return mensagem; }
    public LocalDateTime getProcessadoEm() { return processadoEm; }
}
