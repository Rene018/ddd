package com.example.crm.domain.opportunity.events;

import com.example.crm.domain.opportunity.model.OpportunityId;
import com.example.crm.domain.opportunity.model.OpportunityStage;
import com.example.crm.domain.shared.DomainEvent;

import java.time.Instant;

public record StageAdvancedEvent(
    OpportunityId opportunityId,
    String title,
    OpportunityStage from,
    OpportunityStage to,
    Instant occurredOn
) implements DomainEvent {

    public StageAdvancedEvent(OpportunityId id, String title, OpportunityStage from, OpportunityStage to) {
        this(id, title, from, to, Instant.now());
    }
}
