package com.example.crm.domain.opportunity.repository;

import com.example.crm.domain.contact.model.ContactId;
import com.example.crm.domain.opportunity.model.Opportunity;
import com.example.crm.domain.opportunity.model.OpportunityId;
import com.example.crm.domain.opportunity.model.OpportunityStage;

import java.util.List;
import java.util.Optional;

public interface OpportunityRepository {
    void save(Opportunity opportunity);
    Optional<Opportunity> findById(OpportunityId id);
    List<Opportunity> findByContactId(ContactId contactId);
    List<Opportunity> findByStage(OpportunityStage stage);
    List<Opportunity> findByOwnerId(String ownerId);
    List<Opportunity> findAllOpen();
}
