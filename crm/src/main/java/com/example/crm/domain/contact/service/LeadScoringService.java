package com.example.crm.domain.contact.service;

import com.example.crm.domain.contact.model.Contact;
import com.example.crm.domain.contact.model.ContactStatus;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DOMAIN SERVICE: Calcula el "lead score" de un contacto.
 * Es un servicio de dominio porque la lógica involucra reglas de negocio puras,
 * pero no pertenece al estado del agregado Contact (es una proyección calculada).
 */
@Service
public class LeadScoringService {

    public LeadScoreReport score(Contact contact) {
        Map<String, Integer> breakdown = new LinkedHashMap<>();

        // Completitud del perfil
        breakdown.put("tiene_email",   20);
        breakdown.put("tiene_telefono", contact.getPhone().isPresent() ? 15 : 0);
        breakdown.put("tiene_empresa",  contact.getCompany().isPresent() ? 10 : 0);

        // Tamaño de empresa
        int companyScore = contact.getCompanySizeEstimate()
            .map(size -> size > 500 ? 25 : size > 100 ? 15 : size > 10 ? 5 : 0)
            .orElse(0);
        breakdown.put("tamaño_empresa", companyScore);

        // Estado en el ciclo de vida
        int statusScore = switch (contact.getStatus()) {
            case CUSTOMER  -> 30;
            case PROSPECT  -> 15;
            case LEAD      -> 0;
            case CHURNED   -> -20;
        };
        breakdown.put("estado_ciclo_vida", statusScore);

        int total = breakdown.values().stream().mapToInt(Integer::intValue).sum();
        total = Math.max(0, Math.min(100, total));

        LeadTemperature temperature = total >= 70 ? LeadTemperature.HOT
                                    : total >= 40 ? LeadTemperature.WARM
                                                  : LeadTemperature.COLD;

        return new LeadScoreReport(total, temperature, breakdown);
    }

    public enum LeadTemperature { COLD, WARM, HOT }

    public record LeadScoreReport(int score, LeadTemperature temperature, Map<String, Integer> breakdown) {}
}
