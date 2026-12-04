package by.bsuir.sales.service;

import by.bsuir.sales.dto.DashboardDto;
import by.bsuir.sales.dto.PlanDto;
import by.bsuir.sales.entity.Deal;
import by.bsuir.sales.entity.KpiType;
import by.bsuir.sales.entity.Manager;
import by.bsuir.sales.entity.SalesPlan;
import by.bsuir.sales.exception.BusinessException;
import by.bsuir.sales.repository.DealRepository;
import by.bsuir.sales.repository.DealStageRepository;
import by.bsuir.sales.repository.ManagerRepository;
import by.bsuir.sales.repository.SalesPlanRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static by.bsuir.sales.service.TestDeals.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KpiServiceTest {

    @Mock
    private DealRepository dealRepository;
    @Mock
    private DealStageRepository dealStageRepository;
    @Mock
    private ManagerRepository managerRepository;
    @Mock
    private SalesPlanRepository salesPlanRepository;

    @InjectMocks
    private KpiService kpiService;

    private final Manager ivanov = manager(1, "Иванов Иван");
    private final Manager petrov = manager(2, "Петров Пётр");

    @Test
    @DisplayName("Факт плана считается по сделкам своего менеджера за период плана")
    void evaluatesPlansPerManager() {
        SalesPlan plan = plan(ivanov, "REVENUE", "50000", "2026-03-01", "2026-03-31");
        when(dealRepository.findRelevantForPeriod(any(), any())).thenReturn(List.of(
                deal(ivanov, WON, "30000", "2026-03-01", "2026-03-10"),
                deal(ivanov, WON, "15000", "2026-03-05", "2026-03-25"),
                deal(petrov, WON, "90000", "2026-03-05", "2026-03-25")));  // чужая сделка не учитывается

        PlanDto result = kpiService.evaluatePlans(List.of(plan)).getFirst();

        assertThat(result.factValue()).isEqualByComparingTo("45000");
        assertThat(result.deviation()).isEqualByComparingTo("-5000");
        assertThat(result.completionPercent()).isEqualByComparingTo("90");
        assertThat(result.status()).isEqualTo(KpiCalculator.STATUS_WARNING);
    }

    @Test
    @DisplayName("Дашборд: менеджеры отсортированы по выручке, KPI отдела суммируются")
    void dashboardRanksManagersByRevenue() {
        LocalDate start = LocalDate.of(2026, 1, 1);
        LocalDate end = LocalDate.of(2026, 3, 31);
        List<Deal> deals = List.of(
                deal(ivanov, WON, "10000", "2026-01-10", "2026-01-20"),
                deal(petrov, WON, "40000", "2026-02-01", "2026-02-15"),
                deal(petrov, LOST, "5000", "2026-02-01", "2026-02-20"),
                deal(ivanov, OPEN, "8000", "2026-03-01", null));
        when(dealRepository.findRelevantForPeriod(start, end)).thenReturn(deals);
        when(dealRepository.findAllWithDetails()).thenReturn(deals);
        when(managerRepository.findAllWithDetails()).thenReturn(List.of(ivanov, petrov));
        when(dealStageRepository.findAllByOrderByOrderIndexAsc()).thenReturn(List.of(OPEN, WON, LOST));

        DashboardDto dashboard = kpiService.getDashboard(start, end);

        assertThat(dashboard.metrics().revenue()).isEqualByComparingTo("50000");
        assertThat(dashboard.metrics().conversion()).isEqualByComparingTo("66.67");
        assertThat(dashboard.openDealsCount()).isEqualTo(1);
        assertThat(dashboard.managers()).extracting(m -> m.managerName())
                .containsExactly("Петров Пётр", "Иванов Иван");
        assertThat(dashboard.monthlySales()).hasSize(3);
    }

    @Test
    @DisplayName("Некорректный период отклоняется")
    void rejectsInvertedPeriod() {
        assertThatThrownBy(() -> kpiService.getDashboard(LocalDate.of(2026, 5, 1), LocalDate.of(2026, 4, 1)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("раньше даты начала");
    }

    private static SalesPlan plan(Manager manager, String code, String value, String start, String end) {
        KpiType type = new KpiType();
        type.setId(1);
        type.setCode(code);
        type.setName(code);
        SalesPlan plan = new SalesPlan();
        plan.setId(1);
        plan.setManager(manager);
        plan.setKpiType(type);
        plan.setPlanValue(new BigDecimal(value));
        plan.setStartDate(LocalDate.parse(start));
        plan.setEndDate(LocalDate.parse(end));
        return plan;
    }
}
