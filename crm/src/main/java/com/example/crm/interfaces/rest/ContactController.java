package com.example.crm.interfaces.rest;

import com.example.crm.application.contact.ContactApplicationService;
import com.example.crm.application.contact.command.CreateContactCommand;
import com.example.crm.domain.contact.model.Contact;
import com.example.crm.domain.contact.service.LeadScoringService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {

    private final ContactApplicationService contactService;

    public ContactController(ContactApplicationService contactService) {
        this.contactService = contactService;
    }

    @PostMapping
    public ResponseEntity<ContactResponse> create(@RequestBody CreateContactRequest req) {
        var id = contactService.createContact(new CreateContactCommand(
            req.firstName(), req.lastName(), req.email(),
            req.countryCode(), req.phone(), req.company(), req.companySizeEstimate()
        ));
        var contact = contactService.getContact(id.toString());
        return ResponseEntity.created(URI.create("/api/contacts/" + id)).body(toResponse(contact));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactResponse> get(@PathVariable String id) {
        return ResponseEntity.ok(toResponse(contactService.getContact(id)));
    }

    @GetMapping("/{id}/score")
    public ResponseEntity<LeadScoringService.LeadScoreReport> score(@PathVariable String id) {
        return ResponseEntity.ok(contactService.getLeadScore(id));
    }

    @PostMapping("/{id}/qualify")
    public ResponseEntity<Void> qualify(@PathVariable String id) {
        contactService.qualifyLead(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/churn")
    public ResponseEntity<Void> churn(@PathVariable String id, @RequestBody Map<String, String> body) {
        contactService.churnContact(id, body.get("reason"));
        return ResponseEntity.ok().build();
    }

    @GetMapping("/leads")
    public ResponseEntity<List<ContactResponse>> leads() {
        return ResponseEntity.ok(contactService.getLeads().stream().map(this::toResponse).toList());
    }

    @GetMapping("/customers")
    public ResponseEntity<List<ContactResponse>> customers() {
        return ResponseEntity.ok(contactService.getCustomers().stream().map(this::toResponse).toList());
    }

    @ExceptionHandler(ContactApplicationService.ContactNotFoundException.class)
    public ResponseEntity<Void> notFound() { return ResponseEntity.notFound().build(); }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    private ContactResponse toResponse(Contact c) {
        return new ContactResponse(
            c.getId().toString(), c.getFullName(), c.getEmail().getValue(),
            c.getPhone().map(p -> p.getFullNumber()).orElse(null),
            c.getCompany().orElse(null), c.getCompanySizeEstimate().orElse(null),
            c.getStatus().name(), c.getCreatedAt()
        );
    }

    record CreateContactRequest(String firstName, String lastName, String email,
                                String countryCode, String phone,
                                String company, Integer companySizeEstimate) {}
    record ContactResponse(String id, String fullName, String email, String phone,
                           String company, Integer companySizeEstimate,
                           String status, Instant createdAt) {}
}
