package by.bsuir.sales.dto;

import java.math.BigDecimal;

/**
 * @param month    месяц в формате yyyy-MM
 */
public record MonthlySalesDto(
        String month,
        BigDecimal revenue,
        long wonCount,
        long newDeals) {
}
