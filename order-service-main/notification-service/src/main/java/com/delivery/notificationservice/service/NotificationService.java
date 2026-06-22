package com.delivery.notificationservice.service;

import com.delivery.notificationservice.channel.ChannelRegistry;
import com.delivery.notificationservice.dto.NotificationRequest;
import com.delivery.notificationservice.facade.NotificationFacade;
import com.delivery.notificationservice.model.Notification;
import com.delivery.notificationservice.model.NotificationChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationFacade notificationFacade;
    private final ChannelRegistry channelRegistry;
    private final Map<String, Notification> notificacoes = new ConcurrentHashMap<>();

    public NotificationService(NotificationFacade notificationFacade, ChannelRegistry channelRegistry) {
        this.notificationFacade = notificationFacade;
        this.channelRegistry = channelRegistry;
    }

    public Notification enviar(NotificationRequest request) {
        Notification notification = notificationFacade.enviar(request);
        notificacoes.put(notification.getId(), notification);
        log.info("Notificacao {} armazenada com status {}", notification.getId(), notification.getStatus());
        return notification;
    }

    public List<Notification> listar() {
        return new ArrayList<>(notificacoes.values());
    }

    public Optional<Notification> buscarPorId(String id) {
        return Optional.ofNullable(notificacoes.get(id));
    }

    public List<NotificationChannel> listarCanais() {
        return channelRegistry.getCanaisDisponiveis();
    }
}
