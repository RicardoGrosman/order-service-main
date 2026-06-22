package com.delivery.orderservice.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Order {

    private String id;
    private String clienteNome;
    private OrderType tipo;
    private OrderStatus status;
    private String endereco;
    private String formaPagamento;
    private String cupom;
    private List<OrderItem> itens;
    private BigDecimal taxaEntrega;
    private BigDecimal total;
    private LocalDateTime criadoEm;

    public Order() {
        this.id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.itens = new ArrayList<>();
        this.status = OrderStatus.PENDENTE;
        this.criadoEm = LocalDateTime.now();
        this.taxaEntrega = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
    }

    public void calcularTotal() {
        BigDecimal subtotal = itens.stream()
                .map(OrderItem::getPrecoFinal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.total = subtotal.add(taxaEntrega);
    }

    // Getters e Setters

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getClienteNome() { return clienteNome; }
    public void setClienteNome(String clienteNome) { this.clienteNome = clienteNome; }

    public OrderType getTipo() { return tipo; }
    public void setTipo(OrderType tipo) { this.tipo = tipo; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }

    public String getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(String formaPagamento) { this.formaPagamento = formaPagamento; }

    public String getCupom() { return cupom; }
    public void setCupom(String cupom) { this.cupom = cupom; }

    public List<OrderItem> getItens() { return itens; }
    public void setItens(List<OrderItem> itens) { this.itens = itens; }

    public BigDecimal getTaxaEntrega() { return taxaEntrega; }
    public void setTaxaEntrega(BigDecimal taxaEntrega) { this.taxaEntrega = taxaEntrega; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
