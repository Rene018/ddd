package com.example.crm.domain.opportunity.model;

import java.util.Set;

/**
 * Cada etapa del pipeline tiene una probabilidad de cierre asociada.
 * Las transiciones válidas están definidas aquí — el dominio controla la máquina de estados.
 *
 * Flujo normal:  PROSPECTING → QUALIFICATION → PROPOSAL → NEGOTIATION → CLOSED_WON
 *                                                                      ↘ CLOSED_LOST
 * Desde cualquier etapa abierta se puede ir a CLOSED_LOST.
 */
public enum OpportunityStage {

    PROSPECTING(10, Set.of("QUALIFICATION", "CLOSED_LOST")),
    QUALIFICATION(25, Set.of("PROPOSAL", "CLOSED_LOST")),
    PROPOSAL(50, Set.of("NEGOTIATION", "CLOSED_LOST")),
    NEGOTIATION(75, Set.of("CLOSED_WON", "CLOSED_LOST")),
    CLOSED_WON(100, Set.of()),
    CLOSED_LOST(0, Set.of());

    private final int probability;
    private final Set<String> validTransitions;

    OpportunityStage(int probability, Set<String> validTransitions) {
        this.probability = probability;
        this.validTransitions = validTransitions;
    }

    public int getProbability() { return probability; }
    public boolean isClosed() { return this == CLOSED_WON || this == CLOSED_LOST; }
    public boolean isWon() { return this == CLOSED_WON; }

    public boolean canTransitionTo(OpportunityStage next) {
        return validTransitions.contains(next.name());
    }
}
