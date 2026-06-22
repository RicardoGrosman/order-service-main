package com.delivery.orderservice.config;

import com.delivery.orderservice.chain.EnderecoValidator;
import com.delivery.orderservice.chain.ItensValidator;
import com.delivery.orderservice.chain.OrderValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * PADRÃO CHAIN OF RESPONSIBILITY - Configuração da Cadeia
 * Monta a cadeia de validação: Itens -> Endereço
 */
@Configuration
public class ValidationChainConfig {

    @Bean
    public OrderValidator validationChain(
            ItensValidator itensValidator,
            EnderecoValidator enderecoValidator) {

        itensValidator.setNext(enderecoValidator);

        return itensValidator;
    }
}
