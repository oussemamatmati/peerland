package com.geniuslab.profiling.messaging;

import com.geniuslab.profiling.event.ProfileImportedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ProfileEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(ProfileEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String profileImportedKey;

    public ProfileEventPublisher(RabbitTemplate rabbitTemplate,
                                 @Value("${app.messaging.exchange}") String exchange,
                                 @Value("${app.messaging.profile-imported-key}") String profileImportedKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.profileImportedKey = profileImportedKey;
    }

    public void publishProfileImported(ProfileImportedEvent event) {
        rabbitTemplate.convertAndSend(exchange, profileImportedKey, event);
        log.info("ProfileImported publie : import={} profils={}", event.importId(), event.profileIds().size());
    }
}
