package com.example.crm.interfaces.rest;

import com.example.crm.application.opportunity.OpportunityApplicationService;
import com.example.crm.application.opportunity.command.CreateOpportunityCommand;
import com.example.crm.domain.opportunity.model.Opportunity;
import com.example.crm.domain.opportunity.model.OpportunityStage;
import com.example.crm.domain.opportunity.service.PipelineService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/opportunities")
public class OpportunityController {

    private final OpportunityApplicationService opportunityService;

    public OpportunityController(OpportunityApplicationService opportunityService) {
        this.opportunityService = opportunityService;
    }

    @PostMapping
    public ResponseEntity<OpportunityResponse> create(@RequestBody CreateOpportunityRequest req) {
        var id = opportunityService.createOpportunity(new CreateOpportunityCommand(
            req.contactId(), req.title(), req.description(),
            req.expectedValue(), req.currency(), req.expectedCloseDate(), req.ownerId()
        ));
        var opp = opportunityService.getOpportunity(id.toString());
        return ResponseEntity.created(URI.create("/api/opportunities/" + id)).body(toResponse(opp));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OpportunityResponse> get(@PathVariable String id) {
        return ResponseEntity.ok(toResponse(opportunityService.getOpportunity(id)));
    }

    @PostMapping("/{id}/advance")
    public ResponseEntity<Void> advance(@PathVariable String id, @RequestBody Map<String, String> body) {
        opportunityService.advanceStage(id, OpportunityStage.valueOf(body.get("stage")));
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/win")
    public ResponseEntity<Void> win(@PathVariable String id) {
        opportunityService.winOpportunity(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/lose")
    public ResponseEntity<Void> lose(@PathVariable String id, @RequestBody Map<String, String> body) {
        opportunityService.loseOpportunity(id, body.get("reason"));
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/activities")
    public ResponseEntity<Map<String, UUID>> scheduleActivity(@PathVariable String id,
                                                              @RequestBody ScheduleActivityRequest req) {
        var activityId = opportunityService.scheduleActivity(
            id, req.type(), req.description(), req.performedBy(), req.scheduledAt()
        );
        return ResponseEntity.ok(Map.of("activityId", activityId));
    }

    @PostMapping("/{id}/activities/{activityId}/complete")
    public ResponseEntity<Void> completeActivity(@PathVariable String id,
                                                 @PathVariable UUID activityId,
                                                 @RequestBody Map<String, String> body) {
        opportunityService.completeActivity(id, activityId, body.get("outcome"));
        return ResponseEntity.ok().build();
    }

    @GetMapping("/pipeline")
    public ResponseEntity<PipelineService.PipelineReport> pipeline(
        @RequestParam(required = false) String ownerId,
        @RequestParam(defaultValue = "USD") String currency) {
        return ResponseEntity.ok(opportunityService.getPipelineReport(ownerId, currency));
    }

    @GetMapping("/contact/{contactId}")
    public ResponseEntity<?> byContact(@PathVariable String contactId) {
        return ResponseEntity.ok(
            opportunityService.getOpportunitiesByContact(contactId).stream().map(this::toResponse).toList()
        );
    }

    @ExceptionHandler(OpportunityApplicationService.OpportunityNotFoundException.class)
    public ResponseEntity<Void> notFound() { return ResponseEntity.notFound().build(); }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, String>> badRequest(RuntimeException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    private OpportunityResponse toResponse(Opportunity o) {
        return new OpportunityResponse(
            o.getId().toString(), o.getContactId().toString(), o.getTitle(),
            o.getExpectedValue().getAmount(), o.getExpectedValue().getCurrency(),
            o.weightedValue().getAmount(), o.getStage().name(),
            o.getStage().getProbability(), o.getExpectedCloseDate(),
            o.isOverdue(), o.getOwnerId(), o.getCreatedAt()
        );
    }

    record CreateOpportunityRequest(String contactId, String title, String description,
                                    double expectedValue, String currency,
                                    LocalDate expectedCloseDate, String ownerId) {}
    record ScheduleActivityRequest(String type, String description, String performedBy, Instant scheduledAt) {}
    record OpportunityResponse(String id, String contactId, String title,
                               BigDecimal expectedValue, String currency, BigDecimal weightedValue,
                               String stage, int probability, LocalDate expectedCloseDate,
                               boolean overdue, String ownerId, Instant createdAt) {}
}
