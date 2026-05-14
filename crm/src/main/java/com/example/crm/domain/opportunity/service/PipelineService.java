package com.example.crm.domain.opportunity.service;

import com.example.crm.domain.opportunity.model.Opportunity;
import com.example.crm.domain.opportunity.model.OpportunityStage;
import com.example.crm.domain.shared.Money;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * DOMAIN SERVICE: Analítica del pipeline de ventas.
 * Opera sobre una colección de Opportunities — lógica que no pertenece a ninguna instancia sola.
 * Recibe los datos como parámetro — no accede a repositorios (eso es responsabilidad de Application).
 */
@Service
public class PipelineService {

    public PipelineReport analyze(List<Opportunity> opportunities, String currency) {
        var open = opportunities.stream().filter(o -> !o.getStage().isClosed()).toList();

        Money totalValue = open.stream()
            .map(Opportunity::getExpectedValue)
            .reduce(Money.zero(currency), Money::add);

        Money weightedValue = open.stream()
            .map(Opportunity::weightedValue)
            .reduce(Money.zero(currency), Money::add);

        Map<OpportunityStage, Long> countByStage = open.stream()
            .collect(Collectors.groupingBy(Opportunity::getStage, Collectors.counting()));

        long overdueCount = open.stream().filter(Opportunity::isOverdue).count();

        double winRate = calculateWinRate(opportunities);

        return new PipelineReport(totalValue, weightedValue, countByStage, overdueCount, winRate, open.size());
    }

    private double calculateWinRate(List<Opportunity> all) {
        long closed = all.stream().filter(o -> o.getStage().isClosed()).count();
        if (closed == 0) return 0.0;
        long won = all.stream().filter(o -> o.getStage().isWon()).count();
        return (double) won / closed * 100;
    }

    public record PipelineReport(
        Money totalValue,
        Money weightedValue,
        Map<OpportunityStage, Long> countByStage,
        long overdueCount,
        double winRatePercent,
        int openCount
    ) {}
}
