package by.bsuir.sales.dto;

import java.math.BigDecimal;

/**
 * Строка отчёта: показатели одного менеджера за один отчётный интервал.
 *
 * @param periodKey   ключ интервала (2026-03, 2026-Q1, 2026)
 * @param periodLabel подпись интервала (Март 2026, 1 кв. 2026, 2026 г.)
 * @param revenuePlan сумма планов по выручке, период которых целиком входит в интервал
 * @param completionPercent выполнение плана по выручке, %
 */
public record ReportRowDto(
        String periodKey,
        String periodLabel,
        Integer managerId,
        String managerName,
        long newDeals,
        long wonCount,
        long lostCount,
        BigDecimal revenue,
        BigDecimal avgCheck,
        BigDecimal conversion,
        BigDecimal revenuePlan,
        BigDecimal completionPercent) {
}
