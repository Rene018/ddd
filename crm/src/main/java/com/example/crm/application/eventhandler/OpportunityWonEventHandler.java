package com.example.crm.application.eventhandler;

import com.example.crm.application.contact.ContactApplicationService;
import com.example.crm.domain.opportunity.events.OpportunityWonEvent;
import com.example.crm.domain.opportunity.events.StageAdvancedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * EVENT HANDLER: El puente entre los Bounded Contexts.
 *
 * Este componente vive en la capa de Application, no en el dominio.
 * Escucha eventos de Opportunity y coordina acciones en el contexto de Contact.
 *
 * Flujo:
 *   Opportunity.win()
 *     → publica OpportunityWonEvent
 *       → este handler lo recibe
 *         → llama ContactApplicationService.convertToCustomer()
 *           → Contact emite ContactStatusChangedEvent (PROSPECT → CUSTOMER)
 *
 * Ni Opportunity sabe de Contact, ni Contact sabe de Opportunity.
 */
@Component
public class OpportunityWonEventHandler {

    private static final Logger log = LoggerFactory.getLogger(OpportunityWonEventHandler.class);

    private final ContactApplicationService contactService;

    public OpportunityWonEventHandler(ContactApplicationService contactService) {
        this.contactService = contactService;
    }

    @EventListener
    public void onOpportunityWon(OpportunityWonEvent event) {
        log.info("Oportunidad ganada: '{}' ({}). Convirtiendo contacto {} a CUSTOMER.",
            event.title(), event.value(), event.contactId());

        contactService.convertToCustomer(event.contactId().toString());
    }

    @EventListener
    public void onStageAdvanced(StageAdvancedEvent event) {
        log.info("Pipeline: '{}' avanzó de {} → {} ({}%)",
            event.title(),
            event.from(),
            event.to(),
            event.to().getProbability()
        );
        // Aquí podrías enviar un email, notificar a Slack, actualizar un dashboard, etc.
    }
}
