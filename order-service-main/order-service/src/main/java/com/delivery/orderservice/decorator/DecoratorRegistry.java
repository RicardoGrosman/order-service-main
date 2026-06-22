package com.delivery.orderservice.decorator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * PADRÃO DECORATOR - Registro Dinâmico
 * Aplica decoradores dinamicamente usando um mapa de funções,
 * eliminando a necessidade de switch/case.
 */
@Component
public class DecoratorRegistry {

    private static final Logger log = LoggerFactory.getLogger(DecoratorRegistry.class);

    private final Map<String, Function<OrderItemComponent, OrderItemComponent>> decorators = new HashMap<>();

    public DecoratorRegistry() {
        decorators.put("EMBALAGEM_PRESENTE", EmbalagemPresenteDecorator::new);
        decorators.put("PORCAO_EXTRA", PorcaoExtraDecorator::new);
        decorators.put("MOLHO_ESPECIAL", MolhoEspecialDecorator::new);
    }

    /**
     * Aplica uma lista de extras (decoradores) dinamicamente sobre o item base.
     */
    public OrderItemComponent aplicarExtras(OrderItemComponent item, List<String> extras) {
        if (extras == null || extras.isEmpty()) {
            return item;
        }

        OrderItemComponent decorado = item;
        for (String extra : extras) {
            Function<OrderItemComponent, OrderItemComponent> decoratorFn = decorators.get(extra.toUpperCase());
            if (decoratorFn != null) {
                decorado = decoratorFn.apply(decorado);
                log.info("Decorator aplicado: {} -> {}", extra, decorado.getDescricao());
            } else {
                log.warn("Extra desconhecido ignorado: {}", extra);
            }
        }
        return decorado;
    }

    /**
     * Retorna os nomes dos extras disponíveis.
     */
    public List<String> getExtrasDisponiveis() {
        return List.copyOf(decorators.keySet());
    }
}
