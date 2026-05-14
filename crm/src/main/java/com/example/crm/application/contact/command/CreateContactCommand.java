package com.example.crm.application.contact.command;

public record CreateContactCommand(
    String firstName,
    String lastName,
    String email,
    String countryCode,
    String phone,
    String company,
    Integer companySizeEstimate
) {}
