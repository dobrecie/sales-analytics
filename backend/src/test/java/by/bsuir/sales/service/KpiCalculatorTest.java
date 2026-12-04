package by.bsuir.sales.service;

import by.bsuir.sales.dto.KpiMetricsDto;
import by.bsuir.sales.dto.MonthlySalesDto;
import by.bsuir.sales.entity.Deal;
import by.bsuir.sales.entity.Manager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static by.bsuir.sales.service.TestDeals.*;
import static org.assertj.core.api.Assertions.assertThat;

class KpiCalculatorTest {

    private static final LocalDate START = LocalDate.of(2026, 3, 1);
    private static final LocalDate END = LocalDate.of(2026, 3, 31);
    private final Manager manager = manager(1, "Иванов");

    @Test
    @DisplayName("KPI считаются только по сделкам, закрытым в периоде")
    void calculatesMetricsForPeriod() {
        List<Deal> deals = List.of(
                deal(manager, WON, "10000", "2026-02-20", "2026-03-05"),   // выиграна в марте
                deal(manager, WON, "30000", "2026-03-02", "2026-03-20"),   // выиграна в марте
                deal(manager, LOST, "5000", "2026-03-03", "2026-03-10"),   // проиграна в марте
                deal(manager, WON, "99999", "2026-03-10", "2026-04-02"),   // выиграна уже в апреле
                deal(manager, OPEN, "7000", "2026-03-15", null));          // в работе

        KpiMetricsDto m = KpiCalculator.calculate(deals, START, END);

        assertThat(m.revenue()).isEqualByComparingTo("40000");
        assertThat(m.wonCount()).isEqualTo(2);
        assertThat(m.lostCount()).isEqualTo(1);
        assertThat(m.newDeals()).isEqualTo(4);                     // создано в марте 4 сделки
        assertThat(m.conversion()).isEqualByComparingTo("66.67");  // 2 / (2 + 1)
        assertThat(m.avgCheck()).isEqualByComparingTo("20000");    // 40000 / 2
    }

    @Test
    @DisplayName("Пустой период не приводит к делению на ноль")
    void emptyPeriodGivesZeros() {
        KpiMetricsDto m = KpiCalculator.calculate(List.of(), START, END);

        assertThat(m.revenue()).isEqualByComparingTo("0");
        assertThat(m.conversion()).isEqualByComparingTo("0");
        assertThat(m.avgCheck()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("Процент выполнения, отклонение и цветовой статус плана")
    void completionAndStatus() {
        BigDecimal plan = new BigDecimal("100000");

        assertThat(KpiCalculator.completionPercent(plan, new BigDecimal("125000"))).isEqualByComparingTo("125");
        assertThat(KpiCalculator.deviation(plan, new BigDecimal("85000"))).isEqualByComparingTo("-15000");

        assertThat(KpiCalculator.status(new BigDecimal("100"))).isEqualTo(KpiCalculator.STATUS_SUCCESS);
        assertThat(KpiCalculator.status(new BigDecimal("85"))).isEqualTo(KpiCalculator.STATUS_WARNING);
        assertThat(KpiCalculator.status(new BigDecimal("79.99"))).isEqualTo(KpiCalculator.STATUS_DANGER);
        assertThat(KpiCalculator.completionPercent(BigDecimal.ZERO, BigDecimal.TEN)).isNull();
    }

    @Test
    @DisplayName("Помесячная динамика содержит все месяцы периода, включая пустые")
    void monthlyIncludesEmptyMonths() {
        List<Deal> deals = List.of(deal(manager, WON, "1000", "2026-01-10", "2026-01-15"));

        List<MonthlySalesDto> months = KpiCalculator.monthly(deals,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 31));

        assertThat(months).extracting(MonthlySalesDto::month).containsExactly("2026-01", "2026-02", "2026-03");
        assertThat(months.getFirst().revenue()).isEqualByComparingTo("1000");
        assertThat(months.get(1).revenue()).isEqualByComparingTo("0");
    }
}
