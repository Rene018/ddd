package com.example.crm.domain.opportunity.events;

import com.example.crm.domain.contact.model.ContactId;
import com.example.crm.domain.opportunity.model.OpportunityId;
import com.example.crm.domain.shared.DomainEvent;
import com.example.crm.domain.shared.Money;

import java.time.Instant;

/**
 * Este evento cruza Bounded Contexts:
 * Opportunity lo publica → Contact lo escucha y convierte al contacto en CUSTOMER.
 *
 * El desacoplamiento es clave: Opportunity no llama a Contact directamente.
 * Solo describe lo que pasó, y quien esté interesado reacciona.
 */
public record OpportunityWonEvent(
    OpportunityId opportunityId,
    ContactId contactId,        // referencia cruzada — solo el ID, no el objeto
    String title,
    Money value,
    Instant occurredOn
) implements DomainEvent {

    public OpportunityWonEvent(OpportunityId opportunityId, ContactId contactId, String title, Money value) {
        this(opportunityId, contactId, title, value, Instant.now());
    }
}
