package com.delivery.orderservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public class OrderItemRequest {

    @NotBlank(message = "Nome do item é obrigatório")
    private String nome;

    @Min(value = 1, message = "Quantidade mínima é 1")
    private int quantidade;

    @NotNull(message = "Preço unitário é obrigatório")
    private BigDecimal precoUnitario;

    private List<String> extras; // ex: ["EMBALAGEM_PRESENTE", "PORCAO_EXTRA"]

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public BigDecimal getPrecoUnitario() { return precoUnitario; }
    public void setPrecoUnitario(BigDecimal precoUnitario) { this.precoUnitario = precoUnitario; }

    public List<String> getExtras() { return extras; }
    public void setExtras(List<String> extras) { this.extras = extras; }
}
