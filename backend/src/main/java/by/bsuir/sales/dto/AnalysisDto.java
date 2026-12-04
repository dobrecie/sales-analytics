package by.bsuir.sales.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Результат анализа «план/факт» за период (FR-6, FR-9).
 */
public record AnalysisDto(
        LocalDate periodStart,
        LocalDate periodEnd,
        int totalPlans,
        int completedPlans,
        BigDecimal avgCompletion,
        List<PlanDto> rows,
        List<ManagerSummaryDto> managers) {
}
