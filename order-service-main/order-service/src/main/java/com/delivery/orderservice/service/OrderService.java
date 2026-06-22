package com.delivery.orderservice.service;

import com.delivery.orderservice.dto.OrderRequest;
import com.delivery.orderservice.facade.OrderFacade;
import com.delivery.orderservice.model.Order;
import com.delivery.orderservice.model.OrderStatus;
import com.delivery.orderservice.observer.OrderEvent;
import com.delivery.orderservice.observer.OrderEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderFacade orderFacade;
    private final OrderEventPublisher eventPublisher;
    private final Map<String, Order> pedidos = new ConcurrentHashMap<>();

    public OrderService(OrderFacade orderFacade, OrderEventPublisher eventPublisher) {
        this.orderFacade = orderFacade;
        this.eventPublisher = eventPublisher;
    }

    public Order criarPedido(OrderRequest request) {
        Order order = orderFacade.criarPedido(request);
        pedidos.put(order.getId(), order);
        log.info("Pedido {} armazenado com sucesso", order.getId());
        return order;
    }

    public List<Order> listarPedidos() {
        return new ArrayList<>(pedidos.values());
    }

    public Optional<Order> buscarPorId(String id) {
        return Optional.ofNullable(pedidos.get(id));
    }

    public Order atualizarStatus(String id, OrderStatus novoStatus) {
        Order order = pedidos.get(id);
        if (order == null) {
            throw new IllegalArgumentException("Pedido não encontrado: " + id);
        }

        OrderStatus anterior = order.getStatus();
        order.setStatus(novoStatus);
        log.info("Pedido {} atualizado: {} -> {}", id, anterior, novoStatus);

        eventPublisher.publicar(order, OrderEvent.TipoEvento.PEDIDO_ATUALIZADO);
        return order;
    }

    public Order pagarPedido(String id, String formaPagamento) {
        Order order = pedidos.get(id);
        if (order == null) {
            throw new IllegalArgumentException("Pedido não encontrado: " + id);
        }
        if (order.getStatus() != OrderStatus.PENDENTE) {
            throw new IllegalStateException("Pedido " + id + " não está pendente. Status atual: " + order.getStatus());
        }

        return orderFacade.pagarPedido(order, formaPagamento);
    }

    public void cancelarPedido(String id) {
        Order order = pedidos.get(id);
        if (order == null) {
            throw new IllegalArgumentException("Pedido não encontrado: " + id);
        }

        order.setStatus(OrderStatus.CANCELADO);
        eventPublisher.publicar(order, OrderEvent.TipoEvento.PEDIDO_CANCELADO);
        log.info("Pedido {} cancelado", id);
    }
}
