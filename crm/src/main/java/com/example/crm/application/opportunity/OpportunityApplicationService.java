package com.example.crm.application.opportunity;

import com.example.crm.application.contact.ContactApplicationService;
import com.example.crm.application.opportunity.command.CreateOpportunityCommand;
import com.example.crm.domain.contact.model.ContactId;
import com.example.crm.domain.opportunity.model.Opportunity;
import com.example.crm.domain.opportunity.model.OpportunityId;
import com.example.crm.domain.opportunity.model.OpportunityStage;
import com.example.crm.domain.opportunity.repository.OpportunityRepository;
import com.example.crm.domain.opportunity.service.PipelineService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class OpportunityApplicationService {

    private final OpportunityRepository opportunityRepository;
    private final ContactApplicationService contactService;
    private final PipelineService pipelineService;
    private final ApplicationEventPublisher eventPublisher;

    public OpportunityApplicationService(OpportunityRepository opportunityRepository,
                                         ContactApplicationService contactService,
                                         PipelineService pipelineService,
                                         ApplicationEventPublisher eventPublisher) {
        this.opportunityRepository = opportunityRepository;
        this.contactService = contactService;
        this.pipelineService = pipelineService;
        this.eventPublisher = eventPublisher;
    }

    // ── Caso de uso: Abrir oportunidad ────────────────────────────────────────

    public OpportunityId createOpportunity(CreateOpportunityCommand cmd) {
        // Verificamos que el contacto existe antes de crear la oportunidad
        contactService.getContact(cmd.contactId()); // lanza si no existe

        var opportunity = Opportunity.open(
            cmd.contactId(), cmd.title(), cmd.expectedValue(),
            cmd.currency(), cmd.expectedCloseDate(), cmd.ownerId()
        );

        saveAndPublish(opportunity);

        // Calificar automáticamente al contacto cuando se abre una oportunidad
        contactService.qualifyLead(cmd.contactId());

        return opportunity.getId();
    }

    // ── Caso de uso: Avanzar etapa ────────────────────────────────────────────

    public void advanceStage(String opportunityId, OpportunityStage newStage) {
        var opportunity = findOrThrow(opportunityId);
        opportunity.advanceStage(newStage);
        saveAndPublish(opportunity);
    }

    // ── Caso de uso: Ganar oportunidad ────────────────────────────────────────

    public void winOpportunity(String opportunityId) {
        var opportunity = findOrThrow(opportunityId);
        opportunity.win();
        saveAndPublish(opportunity);
        // OpportunityWonEvent será capturado por OpportunityWonEventHandler
        // que convertirá al contacto en CUSTOMER — sin llamada directa aquí
    }

    // ── Caso de uso: Perder oportunidad ───────────────────────────────────────

    public void loseOpportunity(String opportunityId, String reason) {
        var opportunity = findOrThrow(opportunityId);
        opportunity.markAsLost(reason);
        saveAndPublish(opportunity);
    }

    // ── Caso de uso: Registrar actividad ──────────────────────────────────────

    public UUID scheduleActivity(String opportunityId, String type, String description,
                                 String performedBy, Instant scheduledAt) {
        var opportunity = findOrThrow(opportunityId);
        var activity = opportunity.scheduleActivity(
            com.example.crm.domain.opportunity.model.ActivityType.valueOf(type),
            description, performedBy, scheduledAt
        );
        opportunityRepository.save(opportunity);
        return activity.getId();
    }

    public void completeActivity(String opportunityId, UUID activityId, String outcome) {
        var opportunity = findOrThrow(opportunityId);
        opportunity.completeActivity(activityId, outcome);
        opportunityRepository.save(opportunity);
    }

    // ── Caso de uso: Reporte del pipeline ─────────────────────────────────────

    public PipelineService.PipelineReport getPipelineReport(String ownerId, String currency) {
        var opportunities = ownerId != null
            ? opportunityRepository.findByOwnerId(ownerId)
            : opportunityRepository.findAllOpen();
        return pipelineService.analyze(opportunities, currency);
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    public Opportunity getOpportunity(String id) { return findOrThrow(id); }

    public List<Opportunity> getOpportunitiesByContact(String contactId) {
        return opportunityRepository.findByContactId(ContactId.of(contactId));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void saveAndPublish(Opportunity opportunity) {
        opportunityRepository.save(opportunity);
        opportunity.pullDomainEvents().forEach(eventPublisher::publishEvent);
    }

    private Opportunity findOrThrow(String id) {
        return opportunityRepository.findById(OpportunityId.of(id))
            .orElseThrow(() -> new OpportunityNotFoundException("Oportunidad no encontrada: " + id));
    }

    public static class OpportunityNotFoundException extends RuntimeException {
        public OpportunityNotFoundException(String msg) { super(msg); }
    }
}
