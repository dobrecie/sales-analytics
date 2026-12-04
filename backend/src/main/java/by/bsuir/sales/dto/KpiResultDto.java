package by.bsuir.sales.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Зафиксированный (сохранённый) расчёт KPI менеджера.
 */
public record KpiResultDto(
        Integer id,
        Integer managerId,
        String managerName,
        LocalDate periodStart,
        LocalDate periodEnd,
        BigDecimal revenue,
        Integer wonCount,
        BigDecimal avgCheck,
        BigDecimal conversion,
        BigDecimal planValue,
        BigDecimal planPercent,
        BigDecimal deviation,
        LocalDateTime calculatedAt,
        String calculatedBy) {
}
