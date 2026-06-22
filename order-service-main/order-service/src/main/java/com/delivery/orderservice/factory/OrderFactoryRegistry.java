package com.delivery.orderservice.factory;

import com.delivery.orderservice.model.Order;
import com.delivery.orderservice.model.OrderType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * PADRÃO FACTORY - Registry (sem switch/case)
 *
 * Utiliza injeção de dependência do Spring para coletar todas as
 * implementações de OrderFactory automaticamente.
 * O mapa é construído dinamicamente — para adicionar um novo tipo,
 * basta criar uma nova classe que implemente OrderFactory e anotá-la com @Component.
 */
@Component
public class OrderFactoryRegistry {

    private static final Logger log = LoggerFactory.getLogger(OrderFactoryRegistry.class);

    private final Map<OrderType, OrderFactory> factories;

    public OrderFactoryRegistry(List<OrderFactory> factoryList) {
        this.factories = factoryList.stream()
                .collect(Collectors.toMap(OrderFactory::getTipo, Function.identity()));
        log.info("Factories registradas: {}", factories.keySet());
    }

    /**
     * Cria um pedido baseado no tipo informado — sem switch/case.
     */
    public Order criarPedido(String tipo) {
        OrderType orderType;
        try {
            orderType = OrderType.valueOf(tipo.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Tipo de pedido inválido: " + tipo
                    + ". Tipos válidos: " + factories.keySet());
        }

        OrderFactory factory = factories.get(orderType);
        if (factory == null) {
            throw new IllegalArgumentException("Nenhuma factory registrada para o tipo: " + orderType);
        }

        log.info("Criando pedido do tipo {} via {}", orderType, factory.getClass().getSimpleName());
        return factory.criarPedido();
    }
}
