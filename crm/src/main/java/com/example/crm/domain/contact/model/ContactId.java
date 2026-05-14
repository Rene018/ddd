package com.example.crm.domain.contact.model;

import java.util.Objects;
import java.util.UUID;

public final class ContactId {
    private final UUID value;

    private ContactId(UUID value) { this.value = Objects.requireNonNull(value); }

    public static ContactId generate() { return new ContactId(UUID.randomUUID()); }
    public static ContactId of(String uuid) { return new ContactId(UUID.fromString(uuid)); }

    public UUID getValue() { return value; }

    @Override public boolean equals(Object o) {
        if (!(o instanceof ContactId c)) return false;
        return value.equals(c.value);
    }
    @Override public int hashCode() { return Objects.hash(value); }
    @Override public String toString() { return value.toString(); }
}
