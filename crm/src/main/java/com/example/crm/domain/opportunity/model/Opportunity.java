package com.example.crm.domain.opportunity.model;

import com.example.crm.domain.contact.model.ContactId;
import com.example.crm.domain.opportunity.events.OpportunityWonEvent;
import com.example.crm.domain.opportunity.events.StageAdvancedEvent;
import com.example.crm.domain.shared.AggregateRoot;
import com.example.crm.domain.shared.Money;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

/**
 * AGGREGATE ROOT: Opportunity
 *
 * Invariantes que protege:
 * - Las transiciones de etapa deben seguir el flujo definido en OpportunityStage
 * - No se pueden agregar actividades a una oportunidad cerrada
 * - El valor esperado no puede ser negativo
 * - No se puede completar una actividad que no existe en esta oportunidad
 */
public class Opportunity extends AggregateRoot {

    private final OpportunityId id;
    private final ContactId contactId;  // referencia por ID — no por objeto (Bounded Context)
    private String title;
    private String description;
    private Money expectedValue;
    private LocalDate expectedCloseDate;
    private OpportunityStage stage;
    private final String ownerId;       // vendedor responsable
    private final List<Activity> activities;
    private String lostReason;
    private final Instant createdAt;
    private Instant updatedAt;

    private Opportunity(OpportunityId id, ContactId contactId, String title,
                        Money expectedValue, LocalDate expectedCloseDate, String ownerId) {
        this.id = id;
        this.contactId = Objects.requireNonNull(contactId);
        this.title = requireNonBlank(title, "title");
        this.expectedValue = Objects.requireNonNull(expectedValue);
        this.expectedCloseDate = Objects.requireNonNull(expectedCloseDate);
        this.ownerId = requireNonBlank(ownerId, "ownerId");
        this.stage = OpportunityStage.PROSPECTING;
        this.activities = new ArrayList<>();
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public static Opportunity open(String contactId, String title, double value,
                                   String currency, LocalDate expectedCloseDate, String ownerId) {
        return new Opportunity(
            OpportunityId.generate(),
            ContactId.of(contactId),
            title,
            Money.of(value, currency),
            expectedCloseDate,
            ownerId
        );
    }

    // ── Máquina de estados ────────────────────────────────────────────────────

    public void advanceStage(OpportunityStage newStage) {
        if (!stage.canTransitionTo(newStage)) {
            throw new IllegalStateException(
                "Transición inválida: %s → %s".formatted(stage, newStage)
            );
        }
        var previous = this.stage;
        this.stage = newStage;
        this.updatedAt = Instant.now();

        registerEvent(new StageAdvancedEvent(id, title, previous, newStage));

        // Evento especial cuando se gana — cruza al Bounded Context de Contact
        if (newStage.isWon()) {
            registerEvent(new OpportunityWonEvent(id, contactId, title, expectedValue));
        }
    }

    public void markAsLost(String reason) {
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("Razón de pérdida requerida");
        this.lostReason = reason;
        advanceStage(OpportunityStage.CLOSED_LOST);
    }

    public void win() {
        advanceStage(OpportunityStage.CLOSED_WON);
    }

    // ── Actividades ───────────────────────────────────────────────────────────

    public Activity scheduleActivity(ActivityType type, String description,
                                     String performedBy, Instant scheduledAt) {
        assertOpen("programar actividades en");
        var activity = new Activity(type, description, performedBy, scheduledAt);
        activities.add(activity);
        this.updatedAt = Instant.now();
        return activity;
    }

    public void completeActivity(UUID activityId, String outcome) {
        var activity = activities.stream()
            .filter(a -> a.getId().equals(activityId))
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException("Actividad no encontrada: " + activityId));
        activity.complete(outcome);
        this.updatedAt = Instant.now();
    }

    // ── Actualización ─────────────────────────────────────────────────────────

    public void updateDetails(String title, String description, double value, LocalDate expectedCloseDate) {
        assertOpen("modificar");
        this.title = requireNonBlank(title, "title");
        this.description = description;
        this.expectedValue = Money.of(value, this.expectedValue.getCurrency());
        this.expectedCloseDate = Objects.requireNonNull(expectedCloseDate);
        this.updatedAt = Instant.now();
    }

    // ── Consultas ─────────────────────────────────────────────────────────────

    public Money weightedValue() {
        return expectedValue.percentage(stage.getProbability());
    }

    public boolean isOverdue() {
        return !stage.isClosed() && LocalDate.now().isAfter(expectedCloseDate);
    }

    public List<Activity> getOverdueActivities() {
        return activities.stream().filter(Activity::isOverdue).toList();
    }

    private void assertOpen(String action) {
        if (stage.isClosed()) throw new IllegalStateException(
            "No se puede %s una oportunidad cerrada (estado: %s)".formatted(action, stage)
        );
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public OpportunityId getId() { return id; }
    public ContactId getContactId() { return contactId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Money getExpectedValue() { return expectedValue; }
    public LocalDate getExpectedCloseDate() { return expectedCloseDate; }
    public OpportunityStage getStage() { return stage; }
    public String getOwnerId() { return ownerId; }
    public List<Activity> getActivities() { return Collections.unmodifiableList(activities); }
    public Optional<String> getLostReason() { return Optional.ofNullable(lostReason); }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    private static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " es obligatorio");
        return value.trim();
    }
}
