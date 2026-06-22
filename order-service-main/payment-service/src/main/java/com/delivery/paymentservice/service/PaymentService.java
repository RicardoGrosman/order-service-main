package com.delivery.paymentservice.service;

import com.delivery.paymentservice.dto.PaymentRequest;
import com.delivery.paymentservice.dto.PaymentResponse;
import com.delivery.paymentservice.observer.PaymentEvent;
import com.delivery.paymentservice.observer.PaymentEventPublisher;
import com.delivery.paymentservice.strategy.PaymentStrategy;
import com.delivery.paymentservice.strategy.PaymentStrategyRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentStrategyRegistry strategyRegistry;
    private final PaymentEventPublisher eventPublisher;
    private final Map<String, PaymentResponse> pagamentos = new ConcurrentHashMap<>();

    public PaymentService(PaymentStrategyRegistry strategyRegistry, PaymentEventPublisher eventPublisher) {
        this.strategyRegistry = strategyRegistry;
        this.eventPublisher = eventPublisher;
    }

    public PaymentResponse processarPagamento(PaymentRequest request) {
        log.info("Processando pagamento do pedido {} via {}", request.getPedidoId(), request.getFormaPagamento());

        // STRATEGY — seleciona dinamicamente a estratégia correta
        PaymentStrategy strategy = strategyRegistry.getStrategy(request.getFormaPagamento());
        PaymentResponse response = strategy.processar(request);

        pagamentos.put(response.getTransacaoId(), response);

        // OBSERVER — publica evento de acordo com o resultado
        PaymentEvent.TipoEvento tipo = response.isAprovado()
                ? PaymentEvent.TipoEvento.PAGAMENTO_APROVADO
                : PaymentEvent.TipoEvento.PAGAMENTO_RECUSADO;

        eventPublisher.publicar(response, tipo);

        log.info("Pagamento {} para pedido {}", response.isAprovado() ? "aprovado" : "recusado", request.getPedidoId());
        return response;
    }

    public Optional<PaymentResponse> buscarPorTransacao(String transacaoId) {
        return Optional.ofNullable(pagamentos.get(transacaoId));
    }

    public List<PaymentResponse> listarPagamentos() {
        return new ArrayList<>(pagamentos.values());
    }

    public List<String> listarFormasDisponiveis() {
        return strategyRegistry.getFormasDisponiveis();
    }
}
