package com.geniuslab.profiling.event;

/** Produit par MS1 (auth). Routing key : account.registered */
public record AccountRegisteredEvent(Long accountId, String keycloakId, String email, String role) {
}
