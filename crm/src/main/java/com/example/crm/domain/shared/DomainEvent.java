package com.example.crm.domain.shared;

import java.time.Instant;

/**
 * Marca un hecho que ya ocurrió en el dominio.
 * Los eventos son inmutables — representan historia, no intención.
 */
public interface DomainEvent {
    Instant occurredOn();
}
