package com.example.crm.domain.opportunity.model;

import java.util.Objects;
import java.util.UUID;

public final class OpportunityId {
    private final UUID value;
    private OpportunityId(UUID value) { this.value = Objects.requireNonNull(value); }
    public static OpportunityId generate() { return new OpportunityId(UUID.randomUUID()); }
    public static OpportunityId of(String uuid) { return new OpportunityId(UUID.fromString(uuid)); }
    public UUID getValue() { return value; }
    @Override public boolean equals(Object o) { return o instanceof OpportunityId id && value.equals(id.value); }
    @Override public int hashCode() { return Objects.hash(value); }
    @Override public String toString() { return value.toString(); }
}
