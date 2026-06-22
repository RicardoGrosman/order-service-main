package com.delivery.notificationservice.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
public class MetricasListener {

    private static final Logger log = LoggerFactory.getLogger(MetricasListener.class);

    private final AtomicLong enviadas = new AtomicLong();
    private final AtomicLong falhadas = new AtomicLong();

    @EventListener
    public void onNotificationEvent(NotificationEvent event) {
        switch (event.getTipoEvento()) {
            case NOTIFICACAO_ENVIADA -> enviadas.incrementAndGet();
            case NOTIFICACAO_FALHOU -> falhadas.incrementAndGet();
        }
        log.info("[METRICAS] Notificacoes enviadas={} | falhadas={}", enviadas.get(), falhadas.get());
    }

    public long getEnviadas() { return enviadas.get(); }
    public long getFalhadas() { return falhadas.get(); }
}
