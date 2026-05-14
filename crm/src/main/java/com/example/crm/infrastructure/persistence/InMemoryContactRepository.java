package com.example.crm.infrastructure.persistence;

import com.example.crm.domain.contact.model.Contact;
import com.example.crm.domain.contact.model.ContactId;
import com.example.crm.domain.contact.model.ContactStatus;
import com.example.crm.domain.contact.model.Email;
import com.example.crm.domain.contact.repository.ContactRepository;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class InMemoryContactRepository implements ContactRepository {

    private final Map<ContactId, Contact> store = new ConcurrentHashMap<>();

    @Override public void save(Contact c) { store.put(c.getId(), c); }
    @Override public Optional<Contact> findById(ContactId id) { return Optional.ofNullable(store.get(id)); }
    @Override public Optional<Contact> findByEmail(Email email) {
        return store.values().stream().filter(c -> c.getEmail().equals(email)).findFirst();
    }
    @Override public List<Contact> findByStatus(ContactStatus status) {
        return store.values().stream().filter(c -> c.getStatus() == status).collect(Collectors.toList());
    }
    @Override public List<Contact> findByCompany(String company) {
        return store.values().stream()
            .filter(c -> c.getCompany().map(company::equalsIgnoreCase).orElse(false))
            .collect(Collectors.toList());
    }
    @Override public boolean existsByEmail(Email email) { return findByEmail(email).isPresent(); }
}
