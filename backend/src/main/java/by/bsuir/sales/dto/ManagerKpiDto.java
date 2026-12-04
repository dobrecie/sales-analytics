package by.bsuir.sales.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * Личные показатели менеджера за период.
 */
public record ManagerKpiDto(
        Integer managerId,
        String managerName,
        String departmentName,
        LocalDate periodStart,
        LocalDate periodEnd,
        KpiMetricsDto metrics,
        List<MonthlySalesDto> monthly,
        List<PlanDto> plans) {
}
