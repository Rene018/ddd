package com.example.crm.application.opportunity.command;

import java.time.LocalDate;

public record CreateOpportunityCommand(
    String contactId,
    String title,
    String description,
    double expectedValue,
    String currency,
    LocalDate expectedCloseDate,
    String ownerId
) {}
