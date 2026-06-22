package com.delivery.paymentservice.strategy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * PADRÃO STRATEGY - Registry (sem switch/case)
 * Coleta todas as implementações de PaymentStrategy via injeção de dependência.
 * Para adicionar nova forma de pagamento, basta criar uma classe @Component
 * que implemente PaymentStrategy — sem alterar este registro.
 */
@Component
public class PaymentStrategyRegistry {

    private static final Logger log = LoggerFactory.getLogger(PaymentStrategyRegistry.class);

    private final Map<String, PaymentStrategy> strategies;

    public PaymentStrategyRegistry(List<PaymentStrategy> strategyList) {
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(PaymentStrategy::getFormaPagamento, Function.identity()));
        log.info("Estratégias de pagamento registradas: {}", strategies.keySet());
    }

    public PaymentStrategy getStrategy(String formaPagamento) {
        PaymentStrategy strategy = strategies.get(formaPagamento.toUpperCase());
        if (strategy == null) {
            throw new IllegalArgumentException(
                    "Forma de pagamento inválida: " + formaPagamento +
                    ". Formas válidas: " + strategies.keySet());
        }
        return strategy;
    }

    public List<String> getFormasDisponiveis() {
        return List.copyOf(strategies.keySet());
    }
}
