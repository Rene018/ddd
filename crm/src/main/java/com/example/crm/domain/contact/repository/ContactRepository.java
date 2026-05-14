package com.example.crm.domain.contact.repository;

import com.example.crm.domain.contact.model.Contact;
import com.example.crm.domain.contact.model.ContactId;
import com.example.crm.domain.contact.model.ContactStatus;
import com.example.crm.domain.contact.model.Email;

import java.util.List;
import java.util.Optional;

public interface ContactRepository {
    void save(Contact contact);
    Optional<Contact> findById(ContactId id);
    Optional<Contact> findByEmail(Email email);
    List<Contact> findByStatus(ContactStatus status);
    List<Contact> findByCompany(String company);
    boolean existsByEmail(Email email);
}
