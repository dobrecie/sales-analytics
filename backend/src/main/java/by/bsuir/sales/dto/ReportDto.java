package by.bsuir.sales.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * Отчёт за период (FR-10).
 *
 * @param type   MONTHLY | QUARTERLY | YEARLY
 * @param totals итоговая строка по всем менеджерам за весь период
 */
public record ReportDto(
        String type,
        LocalDate periodStart,
        LocalDate periodEnd,
        List<ReportRowDto> rows,
        ReportRowDto totals) {
}
