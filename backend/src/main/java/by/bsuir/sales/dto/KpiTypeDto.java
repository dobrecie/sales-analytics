package by.bsuir.sales.dto;

/**
 * @param calculable true, если система умеет автоматически считать факт по этому показателю
 */
public record KpiTypeDto(Integer id, String code, String name, boolean calculable) {
}
