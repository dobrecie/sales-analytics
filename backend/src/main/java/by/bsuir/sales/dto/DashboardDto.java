package by.bsuir.sales.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Данные аналитической панели руководителя (FR-3).
 *
 * @param openDealsCount  количество незакрытых сделок (текущий срез)
 * @param openDealsAmount сумма незакрытых сделок — «вес» воронки
 */
public record DashboardDto(
        LocalDate periodStart,
        LocalDate periodEnd,
        KpiMetricsDto metrics,
        long openDealsCount,
        BigDecimal openDealsAmount,
        List<MonthlySalesDto> monthlySales,
        List<StageDistributionDto> stageDistribution,
        List<ManagerPerformanceDto> managers) {
}
