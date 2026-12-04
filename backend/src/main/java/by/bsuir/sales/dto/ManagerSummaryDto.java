package by.bsuir.sales.dto;

import java.math.BigDecimal;

/**
 * Сводка выполнения планов по менеджеру.
 *
 * @param avgCompletion средний % выполнения по всем планам менеджера
 */
public record ManagerSummaryDto(
        Integer managerId,
        String managerName,
        int planCount,
        int completedCount,
        BigDecimal avgCompletion,
        String status) {
}
