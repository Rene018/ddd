package com.example.crm.domain.contact.model;

/**
 * El ciclo de vida de un contacto en el CRM.
 * LEAD → PROSPECT → CUSTOMER → CHURNED
 * La transición PROSPECT → CUSTOMER ocurre automáticamente vía evento de Opportunity.
 */
public enum ContactStatus {
    LEAD,       // entró al sistema, sin calificar
    PROSPECT,   // calificado, hay una oportunidad abierta
    CUSTOMER,   // oportunidad ganada — es cliente
    CHURNED     // se fue, dejó de ser cliente
}
