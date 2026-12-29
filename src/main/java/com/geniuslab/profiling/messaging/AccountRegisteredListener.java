package com.geniuslab.profiling.messaging;

import com.geniuslab.profiling.event.AccountRegisteredEvent;
import com.geniuslab.profiling.service.ProfileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class AccountRegisteredListener {

    private static final Logger log = LoggerFactory.getLogger(AccountRegisteredListener.class);

    private final ProfileService profileService;

    public AccountRegisteredListener(ProfileService profileService) {
        this.profileService = profileService;
    }

    @RabbitListener(queues = "${app.messaging.account-registered-queue}")
    public void onAccountRegistered(AccountRegisteredEvent event) {
        log.info("AccountRegistered recu : accountId={} role={}", event.accountId(), event.role());
        profileService.createFromAccount(event);
    }
}
