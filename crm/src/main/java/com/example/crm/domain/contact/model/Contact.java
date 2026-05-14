package com.example.crm.domain.contact.model;

import com.example.crm.domain.contact.events.ContactStatusChangedEvent;
import com.example.crm.domain.shared.AggregateRoot;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * AGGREGATE ROOT: Contact
 *
 * Invariantes que protege:
 * - El nombre siempre es obligatorio
 * - Las transiciones de estado siguen el ciclo de vida definido
 * - Un CHURNED no puede volver a ser CUSTOMER directamente
 * - Las transiciones ilegales lanzan excepción con mensaje claro
 */
public class Contact extends AggregateRoot {

    private final ContactId id;
    private String firstName;
    private String lastName;
    private Email email;
    private Phone phone;
    private String company;
    private Integer companySizeEstimate;
    private ContactStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    private Contact(ContactId id, String firstName, String lastName, Email email) {
        this.id = id;
        this.firstName = requireNonBlank(firstName, "firstName");
        this.lastName = requireNonBlank(lastName, "lastName");
        this.email = Objects.requireNonNull(email, "email");
        this.status = ContactStatus.LEAD;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public static Contact create(String firstName, String lastName, String email) {
        var contact = new Contact(ContactId.generate(), firstName, lastName, Email.of(email));
        contact.registerEvent(new ContactStatusChangedEvent(contact.id, null, ContactStatus.LEAD));
        return contact;
    }

    // ── Comportamiento de negocio ─────────────────────────────────────────────

    public void qualify() {
        if (status == ContactStatus.CHURNED) {
            throw new IllegalStateException("Un contacto dado de baja debe re-ingresarse como LEAD");
        }
        if (status == ContactStatus.CUSTOMER || status == ContactStatus.PROSPECT) return; // idempotente
        var from = status;
        this.status = ContactStatus.PROSPECT;
        this.updatedAt = Instant.now();
        registerEvent(new ContactStatusChangedEvent(id, from, ContactStatus.PROSPECT));
    }

    public void convertToCustomer() {
        if (status == ContactStatus.CUSTOMER) return; // idempotente — puede llamarse varias veces
        if (status == ContactStatus.CHURNED) {
            throw new IllegalStateException("No se puede convertir a CUSTOMER un contacto CHURNED");
        }
        var from = status;
        this.status = ContactStatus.CUSTOMER;
        this.updatedAt = Instant.now();
        registerEvent(new ContactStatusChangedEvent(id, from, ContactStatus.CUSTOMER));
    }

    public void churn(String reason) {
        if (status != ContactStatus.CUSTOMER) {
            throw new IllegalStateException("Solo se puede dar de baja a un CUSTOMER");
        }
        this.status = ContactStatus.CHURNED;
        this.updatedAt = Instant.now();
        registerEvent(new ContactStatusChangedEvent(id, ContactStatus.CUSTOMER, ContactStatus.CHURNED));
    }

    public void updateProfile(String firstName, String lastName, String company, Integer companySizeEstimate) {
        this.firstName = requireNonBlank(firstName, "firstName");
        this.lastName = requireNonBlank(lastName, "lastName");
        this.company = company;
        this.companySizeEstimate = companySizeEstimate;
        this.updatedAt = Instant.now();
    }

    public void addPhone(String countryCode, String number) {
        this.phone = Phone.of(countryCode, number);
        this.updatedAt = Instant.now();
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public ContactId getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getFullName() { return firstName + " " + lastName; }
    public Email getEmail() { return email; }
    public Optional<Phone> getPhone() { return Optional.ofNullable(phone); }
    public Optional<String> getCompany() { return Optional.ofNullable(company); }
    public Optional<Integer> getCompanySizeEstimate() { return Optional.ofNullable(companySizeEstimate); }
    public ContactStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    private static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " es obligatorio");
        return value.trim();
    }
}
