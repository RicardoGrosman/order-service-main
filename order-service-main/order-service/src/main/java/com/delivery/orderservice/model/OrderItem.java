package com.delivery.orderservice.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OrderItem {

    private String nome;
    private int quantidade;
    private BigDecimal precoUnitario;
    private List<String> extras;
    private BigDecimal precoFinal;

    public OrderItem() {
        this.extras = new ArrayList<>();
    }

    public OrderItem(String nome, int quantidade, BigDecimal precoUnitario) {
        this.nome = nome;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.extras = new ArrayList<>();
        this.precoFinal = precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    // Getters e Setters

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public BigDecimal getPrecoUnitario() { return precoUnitario; }
    public void setPrecoUnitario(BigDecimal precoUnitario) { this.precoUnitario = precoUnitario; }

    public List<String> getExtras() { return extras; }
    public void setExtras(List<String> extras) { this.extras = extras; }

    public BigDecimal getPrecoFinal() { return precoFinal; }
    public void setPrecoFinal(BigDecimal precoFinal) { this.precoFinal = precoFinal; }
}
