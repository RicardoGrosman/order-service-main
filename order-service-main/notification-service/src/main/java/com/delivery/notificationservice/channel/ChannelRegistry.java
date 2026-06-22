package com.delivery.notificationservice.channel;

import com.delivery.notificationservice.model.NotificationChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ChannelRegistry {

    private static final Logger log = LoggerFactory.getLogger(ChannelRegistry.class);

    private final Map<NotificationChannel, NotificationSender> senders;

    public ChannelRegistry(List<NotificationSender> senderList) {
        this.senders = senderList.stream()
                .collect(Collectors.toMap(NotificationSender::getCanal, Function.identity()));
        log.info("Canais de notificação registrados: {}", senders.keySet());
    }

    public NotificationSender getSender(NotificationChannel canal) {
        NotificationSender sender = senders.get(canal);
        if (sender == null) {
            throw new IllegalArgumentException(
                    "Canal de notificação não suportado: " + canal +
                    ". Canais válidos: " + senders.keySet());
        }
        return sender;
    }

    public List<NotificationChannel> getCanaisDisponiveis() {
        return List.copyOf(senders.keySet());
    }
}
