package com.delivery.orderservice.chain;

import com.delivery.orderservice.dto.OrderRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * PADRÃO CHAIN OF RESPONSIBILITY - Validador de Endereço
 * Verifica se pedidos DELIVERY possuem endereço válido.
 */
@Component
public class EnderecoValidator extends OrderValidator {

    private static final Logger log = LoggerFactory.getLogger(EnderecoValidator.class);

    @Override
    protected void doValidation(OrderRequest request) {
        log.debug("Validando endereço do pedido...");

        if ("DELIVERY".equalsIgnoreCase(request.getTipo())) {
            if (request.getEndereco() == null || request.getEndereco().isBlank()) {
                throw new IllegalArgumentException(
                        "Endereço é obrigatório para pedidos do tipo DELIVERY");
            }
            if (request.getEndereco().length() < 10) {
                throw new IllegalArgumentException(
                        "Endereço muito curto. Informe o endereço completo");
            }
        }

        log.info("Endereço validado com sucesso");
    }
}
