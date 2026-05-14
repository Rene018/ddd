package com.example.crm.application.contact;

import com.example.crm.application.contact.command.CreateContactCommand;
import com.example.crm.domain.contact.model.Contact;
import com.example.crm.domain.contact.model.ContactId;
import com.example.crm.domain.contact.model.ContactStatus;
import com.example.crm.domain.contact.model.Email;
import com.example.crm.domain.contact.repository.ContactRepository;
import com.example.crm.domain.contact.service.LeadScoringService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContactApplicationService {

    private final ContactRepository contactRepository;
    private final LeadScoringService leadScoringService;
    private final ApplicationEventPublisher eventPublisher;

    public ContactApplicationService(ContactRepository contactRepository,
                                     LeadScoringService leadScoringService,
                                     ApplicationEventPublisher eventPublisher) {
        this.contactRepository = contactRepository;
        this.leadScoringService = leadScoringService;
        this.eventPublisher = eventPublisher;
    }

    // ── Caso de uso: Registrar un nuevo contacto ───────────────────────────────

    public ContactId createContact(CreateContactCommand cmd) {
        var email = Email.of(cmd.email());
        if (contactRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Ya existe un contacto con ese email: " + cmd.email());
        }

        var contact = Contact.create(cmd.firstName(), cmd.lastName(), cmd.email());

        if (cmd.phone() != null) contact.addPhone(cmd.countryCode(), cmd.phone());
        if (cmd.company() != null) contact.updateProfile(
            cmd.firstName(), cmd.lastName(), cmd.company(), cmd.companySizeEstimate()
        );

        saveAndPublish(contact);
        return contact.getId();
    }

    // ── Caso de uso: Calificar un lead ────────────────────────────────────────

    public void qualifyLead(String contactId) {
        var contact = findOrThrow(contactId);
        contact.qualify();
        saveAndPublish(contact);
    }

    // ── Caso de uso: Convertir a cliente (llamado por el event handler) ───────

    public void convertToCustomer(String contactId) {
        var contact = findOrThrow(contactId);
        contact.convertToCustomer();
        saveAndPublish(contact);
    }

    // ── Caso de uso: Dar de baja (churn) ──────────────────────────────────────

    public void churnContact(String contactId, String reason) {
        var contact = findOrThrow(contactId);
        contact.churn(reason);
        saveAndPublish(contact);
    }

    // ── Caso de uso: Obtener score de un lead ─────────────────────────────────

    public LeadScoringService.LeadScoreReport getLeadScore(String contactId) {
        var contact = findOrThrow(contactId);
        return leadScoringService.score(contact);
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    public Contact getContact(String contactId) { return findOrThrow(contactId); }
    public List<Contact> getLeads() { return contactRepository.findByStatus(ContactStatus.LEAD); }
    public List<Contact> getCustomers() { return contactRepository.findByStatus(ContactStatus.CUSTOMER); }
    public List<Contact> getContactsByCompany(String company) { return contactRepository.findByCompany(company); }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void saveAndPublish(Contact contact) {
        contactRepository.save(contact);
        // Después de persistir, publicamos los eventos — el orden importa
        contact.pullDomainEvents().forEach(eventPublisher::publishEvent);
    }

    private Contact findOrThrow(String id) {
        return contactRepository.findById(ContactId.of(id))
            .orElseThrow(() -> new ContactNotFoundException("Contacto no encontrado: " + id));
    }

    public static class ContactNotFoundException extends RuntimeException {
        public ContactNotFoundException(String msg) { super(msg); }
    }
}
