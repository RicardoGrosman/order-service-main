package com.delivery.orderservice.chain;

import com.delivery.orderservice.dto.OrderItemRequest;
import com.delivery.orderservice.dto.OrderRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * PADRÃO CHAIN OF RESPONSIBILITY - Validador de Itens
 * Verifica se os itens do pedido são válidos.
 */
@Component
public class ItensValidator extends OrderValidator {

    private static final Logger log = LoggerFactory.getLogger(ItensValidator.class);

    @Override
    protected void doValidation(OrderRequest request) {
        log.debug("Validando itens do pedido...");

        if (request.getItens() == null || request.getItens().isEmpty()) {
            throw new IllegalArgumentException("Pedido deve conter ao menos um item");
        }

        for (OrderItemRequest item : request.getItens()) {
            if (item.getPrecoUnitario() == null || item.getPrecoUnitario().doubleValue() <= 0) {
                throw new IllegalArgumentException(
                        "Preço unitário inválido para o item: " + item.getNome());
            }
            if (item.getQuantidade() <= 0) {
                throw new IllegalArgumentException(
                        "Quantidade inválida para o item: " + item.getNome());
            }
        }

        log.info("Itens validados com sucesso ({} itens)", request.getItens().size());
    }
}
