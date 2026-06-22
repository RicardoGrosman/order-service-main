package com.delivery.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class OrderRequest {

    @NotBlank(message = "Nome do cliente é obrigatório")
    private String clienteNome;

    @NotBlank(message = "Tipo do pedido é obrigatório (DELIVERY ou RETIRADA)")
    private String tipo;

    private String endereco;

    private String cupom;

    @NotEmpty(message = "Pedido deve conter ao menos um item")
    @Valid
    private List<OrderItemRequest> itens;

    public String getClienteNome() { return clienteNome; }
    public void setClienteNome(String clienteNome) { this.clienteNome = clienteNome; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }

    public String getCupom() { return cupom; }
    public void setCupom(String cupom) { this.cupom = cupom; }

    public List<OrderItemRequest> getItens() { return itens; }
    public void setItens(List<OrderItemRequest> itens) { this.itens = itens; }
}
