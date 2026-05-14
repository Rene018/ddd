package com.example.crm.domain.contact.events;

import com.example.crm.domain.contact.model.ContactId;
import com.example.crm.domain.contact.model.ContactStatus;
import com.example.crm.domain.shared.DomainEvent;

import java.time.Instant;

public record ContactStatusChangedEvent(
    ContactId contactId,
    ContactStatus from,
    ContactStatus to,
    Instant occurredOn
) implements DomainEvent {

    public ContactStatusChangedEvent(ContactId contactId, ContactStatus from, ContactStatus to) {
        this(contactId, from, to, Instant.now());
    }
}
