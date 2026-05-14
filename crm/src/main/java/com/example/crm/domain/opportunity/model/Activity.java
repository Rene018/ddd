package com.example.crm.domain.opportunity.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * ENTIDAD dentro del agregado Opportunity.
 * Registra cada interacción con el contacto durante el proceso de venta.
 * Solo se accede y modifica a través de Opportunity.
 */
public class Activity {

    private final UUID id;
    private final ActivityType type;
    private final String description;
    private final String performedBy;    // userId del vendedor
    private final Instant scheduledAt;
    private Instant completedAt;
    private String outcome;

    public Activity(ActivityType type, String description, String performedBy, Instant scheduledAt) {
        this.id = UUID.randomUUID();
        this.type = Objects.requireNonNull(type);
        this.description = Objects.requireNonNull(description);
        this.performedBy = Objects.requireNonNull(performedBy);
        this.scheduledAt = Objects.requireNonNull(scheduledAt);
    }

    public void complete(String outcome) {
        if (this.completedAt != null) throw new IllegalStateException("La actividad ya fue completada");
        this.completedAt = Instant.now();
        this.outcome = outcome;
    }

    public boolean isCompleted() { return completedAt != null; }
    public boolean isOverdue() { return !isCompleted() && Instant.now().isAfter(scheduledAt); }

    public UUID getId() { return id; }
    public ActivityType getType() { return type; }
    public String getDescription() { return description; }
    public String getPerformedBy() { return performedBy; }
    public Instant getScheduledAt() { return scheduledAt; }
    public Instant getCompletedAt() { return completedAt; }
    public String getOutcome() { return outcome; }
}
