package com.example.crm;

import com.example.crm.domain.contact.model.Contact;
import com.example.crm.domain.contact.model.ContactStatus;
import com.example.crm.domain.contact.service.LeadScoringService;
import com.example.crm.domain.opportunity.model.Opportunity;
import com.example.crm.domain.opportunity.model.OpportunityStage;
import com.example.crm.domain.opportunity.service.PipelineService;
import com.example.crm.domain.shared.Money;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SalesPipelineTest {

    // ── Tests del Aggregate Contact ───────────────────────────────────────────

    @Test
    void contactEmpiezaComoLead() {
        var contact = Contact.create("Ana", "García", "ana@empresa.com");
        assertEquals(ContactStatus.LEAD, contact.getStatus());
        assertEquals(1, contact.pullDomainEvents().size()); // ContactStatusChangedEvent
    }

    @Test
    void emailInvalidoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () ->
            Contact.create("Ana", "García", "no-es-un-email")
        );
    }

    @Test
    void contactSeCualificaYSeConvierteEnCustomer() {
        var contact = Contact.create("Pedro", "López", "pedro@startup.io");
        contact.addPhone("+52", "5551234567");
        contact.updateProfile("Pedro", "López", "Startup SA", 250);

        contact.qualify();
        assertEquals(ContactStatus.PROSPECT, contact.getStatus());

        contact.convertToCustomer();
        assertEquals(ContactStatus.CUSTOMER, contact.getStatus());

        // convertToCustomer es idempotente
        contact.convertToCustomer();
        assertEquals(ContactStatus.CUSTOMER, contact.getStatus());
    }

    @Test
    void noSePuedeDarDeBajaUnLead() {
        var contact = Contact.create("María", "Ruiz", "maria@test.com");
        assertThrows(IllegalStateException.class, () -> contact.churn("inactivo"));
    }

    // ── Tests del Lead Scoring (Domain Service) ───────────────────────────────

    @Test
    void leadScoreCalculaCorrectamente() {
        var scoring = new LeadScoringService();

        var contactPobre = Contact.create("Juan", "Sin", "juan@sin.com");
        var reportePobre = scoring.score(contactPobre);
        // Solo tiene email (+20), score = 20
        assertEquals(20, reportePobre.score());
        assertEquals(LeadScoringService.LeadTemperature.COLD, reportePobre.temperature());

        var contactRico = Contact.create("CEO", "Empresa", "ceo@bigcorp.com");
        contactRico.addPhone("+1", "5551234567");
        contactRico.updateProfile("CEO", "Empresa", "BigCorp Inc", 1000);
        contactRico.qualify();
        contactRico.convertToCustomer();
        var reporteRico = scoring.score(contactRico);
        // email(20) + phone(15) + company(10) + size>500(25) + customer(30) = 100
        assertEquals(100, reporteRico.score());
        assertEquals(LeadScoringService.LeadTemperature.HOT, reporteRico.temperature());
    }

    // ── Tests del Aggregate Opportunity ──────────────────────────────────────

    @Test
    void opportunityAvanzaEtapasEnSecuencia() {
        var opp = Opportunity.open("contacto-1", "Licencia Enterprise", 50_000,
            "USD", LocalDate.now().plusMonths(3), "vendedor-1");

        assertEquals(OpportunityStage.PROSPECTING, opp.getStage());
        assertEquals(10, opp.getStage().getProbability());

        opp.advanceStage(OpportunityStage.QUALIFICATION);
        opp.advanceStage(OpportunityStage.PROPOSAL);
        opp.advanceStage(OpportunityStage.NEGOTIATION);

        assertEquals(OpportunityStage.NEGOTIATION, opp.getStage());
        assertEquals(75, opp.getStage().getProbability());

        // Valor ponderado = $50,000 × 75% = $37,500
        assertEquals(Money.of(37_500.0, "USD"), opp.weightedValue());
    }

    @Test
    void noSePuedeAltarEtapaIlegalmente() {
        var opp = Opportunity.open("c-1", "Deal", 1000, "USD",
            LocalDate.now().plusMonths(1), "v-1");

        // No se puede saltar de PROSPECTING directamente a PROPOSAL
        assertThrows(IllegalStateException.class, () ->
            opp.advanceStage(OpportunityStage.PROPOSAL)
        );
    }

    @Test
    void ganarOportunidadPublicaEvento() {
        var opp = Opportunity.open("contacto-1", "Deal Grande", 100_000,
            "USD", LocalDate.now().plusMonths(2), "v-1");
        opp.advanceStage(OpportunityStage.QUALIFICATION);
        opp.advanceStage(OpportunityStage.PROPOSAL);
        opp.advanceStage(OpportunityStage.NEGOTIATION);
        opp.win();

        var events = opp.pullDomainEvents();
        // El último evento debe ser OpportunityWonEvent
        var wonEvent = events.stream()
            .filter(e -> e instanceof com.example.crm.domain.opportunity.events.OpportunityWonEvent)
            .findFirst();
        assertTrue(wonEvent.isPresent());
        assertEquals(OpportunityStage.CLOSED_WON, opp.getStage());
    }

    @Test
    void noSePuedeAgregarActividadAOportunidadCerrada() {
        var opp = Opportunity.open("c-1", "Deal Perdido", 5000, "USD",
            LocalDate.now().plusDays(30), "v-1");
        opp.markAsLost("El cliente eligió a la competencia");

        assertThrows(IllegalStateException.class, () ->
            opp.scheduleActivity(
                com.example.crm.domain.opportunity.model.ActivityType.CALL,
                "Follow up", "v-1", java.time.Instant.now()
            )
        );
    }

    // ── Tests del Pipeline Service (Domain Service) ───────────────────────────

    @Test
    void pipelineCalculaValorPonderadoCorrectamente() {
        var service = new PipelineService();

        var opp1 = Opportunity.open("c-1", "Deal A", 100_000, "USD",
            LocalDate.now().plusMonths(1), "v-1");
        // PROSPECTING = 10% → weighted = $10,000

        var opp2 = Opportunity.open("c-2", "Deal B", 50_000, "USD",
            LocalDate.now().plusMonths(2), "v-1");
        opp2.advanceStage(OpportunityStage.QUALIFICATION);
        opp2.advanceStage(OpportunityStage.PROPOSAL);
        // PROPOSAL = 50% → weighted = $25,000

        var report = service.analyze(List.of(opp1, opp2), "USD");

        assertEquals(Money.of(150_000.0, "USD"), report.totalValue());
        assertEquals(Money.of(35_000.0, "USD"), report.weightedValue()); // 10k + 25k
        assertEquals(2, report.openCount());
    }
}
