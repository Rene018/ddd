package com.example.crm.infrastructure.persistence;

import com.example.crm.domain.contact.model.ContactId;
import com.example.crm.domain.opportunity.model.Opportunity;
import com.example.crm.domain.opportunity.model.OpportunityId;
import com.example.crm.domain.opportunity.model.OpportunityStage;
import com.example.crm.domain.opportunity.repository.OpportunityRepository;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class InMemoryOpportunityRepository implements OpportunityRepository {

    private final Map<OpportunityId, Opportunity> store = new ConcurrentHashMap<>();

    @Override public void save(Opportunity o) { store.put(o.getId(), o); }
    @Override public Optional<Opportunity> findById(OpportunityId id) { return Optional.ofNullable(store.get(id)); }
    @Override public List<Opportunity> findByContactId(ContactId contactId) {
        return store.values().stream().filter(o -> o.getContactId().equals(contactId)).collect(Collectors.toList());
    }
    @Override public List<Opportunity> findByStage(OpportunityStage stage) {
        return store.values().stream().filter(o -> o.getStage() == stage).collect(Collectors.toList());
    }
    @Override public List<Opportunity> findByOwnerId(String ownerId) {
        return store.values().stream().filter(o -> o.getOwnerId().equals(ownerId)).collect(Collectors.toList());
    }
    @Override public List<Opportunity> findAllOpen() {
        return store.values().stream().filter(o -> !o.getStage().isClosed()).collect(Collectors.toList());
    }
}
