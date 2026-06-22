package com.delivery.orderservice.exception;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(String id) {
        super("Pedido não encontrado: " + id);
    }
}
