package by.bsuir.sales.dto;

import java.math.BigDecimal;

public record ManagerPerformanceDto(
        Integer managerId,
        String managerName,
        String departmentName,
        BigDecimal revenue,
        long wonCount,
        long newDeals,
        BigDecimal conversion,
        BigDecimal avgCheck) {
}
