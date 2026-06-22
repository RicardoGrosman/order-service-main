package com.delivery.orderservice.adapter;

import java.math.BigDecimal;

public class PricingResult {

    private final boolean aprovado;
    private final BigDecimal valorFinal;
    private final String cupom;
    private final String mensagem;

    public PricingResult(boolean aprovado, BigDecimal valorFinal, String cupom, String mensagem) {
        this.aprovado = aprovado;
        this.valorFinal = valorFinal;
        this.cupom = cupom;
        this.mensagem = mensagem;
    }

    public boolean isAprovado() { return aprovado; }
    public BigDecimal getValorFinal() { return valorFinal; }
    public String getCupom() { return cupom; }
    public String getMensagem() { return mensagem; }
}