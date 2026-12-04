package by.bsuir.sales.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * План продаж вместе с автоматически рассчитанным фактом (FR-6).
 *
 * @param deviation         факт − план (в единицах показателя)
 * @param completionPercent факт / план × 100
 * @param status            SUCCESS (≥100%), WARNING (≥80%), DANGER (<80%)
 */
public record PlanDto(
        Integer id,
        Integer managerId,
        String managerName,
        Integer kpiTypeId,
        String kpiCode,
        String kpiName,
        BigDecimal planValue,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal factValue,
        BigDecimal deviation,
        BigDecimal completionPercent,
        String status) {
}
