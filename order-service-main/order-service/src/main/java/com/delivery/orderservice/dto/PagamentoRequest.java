package com.delivery.orderservice.dto;

import jakarta.validation.constraints.NotBlank;

public class PagamentoRequest {

    @NotBlank(message = "Forma de pagamento é obrigatória")
    private String formaPagamento;

    public String getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(String formaPagamento) { this.formaPagamento = formaPagamento; }
}
