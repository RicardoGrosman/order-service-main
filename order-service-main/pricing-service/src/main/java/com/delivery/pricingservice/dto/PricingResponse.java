package com.delivery.pricingservice.dto;

import java.math.BigDecimal;

public class PricingResponse {

    private final boolean aprovado;
    private final BigDecimal valorFinal;
    private final String cupom;
    private final String mensagem;

    public PricingResponse(boolean aprovado, BigDecimal valorFinal, String cupom, String mensagem) {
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