package com.example.crm.domain.shared;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base para todos los Aggregate Roots.
 * Cada agregado acumula sus eventos; el Application Service los publica después de guardar.
 * Así el dominio no sabe nada de Spring ni de mensajería.
 */
public abstract class AggregateRoot {

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    protected void registerEvent(DomainEvent event) {
        domainEvents.add(event);
    }

    /**
     * Extrae y limpia los eventos acumulados.
     * El Application Service llama esto después de persistir el agregado.
     */
    public List<DomainEvent> pullDomainEvents() {
        var events = Collections.unmodifiableList(new ArrayList<>(domainEvents));
        domainEvents.clear();
        return events;
    }
}
