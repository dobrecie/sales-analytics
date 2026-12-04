package by.bsuir.sales.dto;

import java.math.BigDecimal;

/**
 * Набор KPI менеджера (или отдела) за период (FR-8).
 *
 * @param revenue    выручка — сумма успешно закрытых в периоде сделок
 * @param wonCount   количество успешно закрытых в периоде сделок
 * @param lostCount  количество проигранных в периоде сделок
 * @param newDeals   количество сделок, созданных в периоде
 * @param conversion конверсия, % = выигранные / (выигранные + проигранные) × 100
 * @param avgCheck   средний чек = выручка / выигранные
 */
public record KpiMetricsDto(
        BigDecimal revenue,
        long wonCount,
        long lostCount,
        long newDeals,
        BigDecimal conversion,
        BigDecimal avgCheck) {

    public static KpiMetricsDto empty() {
        return new KpiMetricsDto(BigDecimal.ZERO, 0, 0, 0, BigDecimal.ZERO, BigDecimal.ZERO);
    }
}
