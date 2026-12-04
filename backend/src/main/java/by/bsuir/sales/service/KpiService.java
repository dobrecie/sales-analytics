package by.bsuir.sales.service;

import by.bsuir.sales.dto.DashboardDto;
import by.bsuir.sales.dto.KpiMetricsDto;
import by.bsuir.sales.dto.ManagerKpiDto;
import by.bsuir.sales.dto.ManagerPerformanceDto;
import by.bsuir.sales.dto.PlanDto;
import by.bsuir.sales.dto.StageDistributionDto;
import by.bsuir.sales.entity.Deal;
import by.bsuir.sales.entity.DealStage;
import by.bsuir.sales.entity.Manager;
import by.bsuir.sales.entity.SalesPlan;
import by.bsuir.sales.exception.BusinessException;
import by.bsuir.sales.exception.NotFoundException;
import by.bsuir.sales.repository.DealRepository;
import by.bsuir.sales.repository.DealStageRepository;
import by.bsuir.sales.repository.ManagerRepository;
import by.bsuir.sales.repository.SalesPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Расчёт KPI: аналитическая панель, личные показатели менеджера, оценка выполнения планов.
 */
@Service
@RequiredArgsConstructor
public class KpiService {

    private final DealRepository dealRepository;
    private final DealStageRepository dealStageRepository;
    private final ManagerRepository managerRepository;
    private final SalesPlanRepository salesPlanRepository;

    /**
     * Аналитическая панель руководителя: KPI отдела, динамика, воронка, рейтинг менеджеров.
     */
    @Transactional(readOnly = true)
    public DashboardDto getDashboard(LocalDate periodStart, LocalDate periodEnd) {
        validatePeriod(periodStart, periodEnd);

        List<Deal> periodDeals = dealRepository.findRelevantForPeriod(periodStart, periodEnd);
        KpiMetricsDto metrics = KpiCalculator.calculate(periodDeals, periodStart, periodEnd);

        // Воронка — текущий срез по всем сделкам (не зависит от периода)
        List<Deal> allDeals = dealRepository.findAllWithDetails();
        List<Deal> openDeals = allDeals.stream().filter(KpiCalculator::isOpen).toList();
        BigDecimal openAmount = openDeals.stream().map(Deal::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<Integer, List<Deal>> byManager = periodDeals.stream()
                .collect(Collectors.groupingBy(d -> d.getManager().getId()));

        List<ManagerPerformanceDto> managers = managerRepository.findAllWithDetails().stream()
                .filter(m -> Boolean.TRUE.equals(m.getIsActive()) || byManager.containsKey(m.getId()))
                .map(m -> toPerformance(m, byManager.getOrDefault(m.getId(), List.of()), periodStart, periodEnd))
                .sorted(Comparator.comparing(ManagerPerformanceDto::revenue).reversed()
                        .thenComparing(ManagerPerformanceDto::managerName))
                .toList();

        return new DashboardDto(
                periodStart,
                periodEnd,
                metrics,
                openDeals.size(),
                openAmount,
                KpiCalculator.monthly(periodDeals, periodStart, periodEnd),
                stageDistribution(allDeals),
                managers);
    }

    /**
     * Личные KPI менеджера за период + его планы с процентом выполнения.
     */
    @Transactional(readOnly = true)
    public ManagerKpiDto getManagerKpi(Integer managerId, LocalDate periodStart, LocalDate periodEnd) {
        validatePeriod(periodStart, periodEnd);
        Manager manager = managerRepository.findWithDetailsById(managerId)
                .orElseThrow(() -> new NotFoundException("Менеджер не найден"));

        List<Deal> deals = dealRepository.findRelevantForPeriodByManager(managerId, periodStart, periodEnd);
        List<PlanDto> plans = evaluatePlans(
                salesPlanRepository.findOverlappingPeriodByManager(managerId, periodStart, periodEnd));

        return new ManagerKpiDto(
                manager.getId(),
                Mappers.managerName(manager),
                manager.getDepartment() != null ? manager.getDepartment().getName() : null,
                periodStart,
                periodEnd,
                KpiCalculator.calculate(deals, periodStart, periodEnd),
                KpiCalculator.monthly(deals, periodStart, periodEnd),
                plans);
    }

    /**
     * Рассчитывает факт и % выполнения для каждого плана (FR-6).
     * Факт считается строго за период самого плана.
     * Сделки загружаются одним запросом на весь охватываемый интервал.
     */
    @Transactional(readOnly = true)
    public List<PlanDto> evaluatePlans(List<SalesPlan> plans) {
        if (plans.isEmpty()) {
            return List.of();
        }
        LocalDate minStart = plans.stream().map(SalesPlan::getStartDate).min(LocalDate::compareTo).orElseThrow();
        LocalDate maxEnd = plans.stream().map(SalesPlan::getEndDate).max(LocalDate::compareTo).orElseThrow();

        Map<Integer, List<Deal>> dealsByManager = dealRepository.findRelevantForPeriod(minStart, maxEnd).stream()
                .collect(Collectors.groupingBy(d -> d.getManager().getId()));

        return plans.stream()
                .map(plan -> toPlanDto(plan, dealsByManager.getOrDefault(plan.getManager().getId(), List.of())))
                .toList();
    }

    static PlanDto toPlanDto(SalesPlan plan, List<Deal> managerDeals) {
        KpiMetricsDto metrics = KpiCalculator.calculate(managerDeals, plan.getStartDate(), plan.getEndDate());
        BigDecimal fact = KpiCalculator.factValue(plan.getKpiType().getCode(), metrics);
        BigDecimal percent = KpiCalculator.completionPercent(plan.getPlanValue(), fact);
        return new PlanDto(
                plan.getId(),
                plan.getManager().getId(),
                Mappers.managerName(plan.getManager()),
                plan.getKpiType().getId(),
                plan.getKpiType().getCode(),
                plan.getKpiType().getName(),
                plan.getPlanValue(),
                plan.getStartDate(),
                plan.getEndDate(),
                fact,
                KpiCalculator.deviation(plan.getPlanValue(), fact),
                percent,
                KpiCalculator.status(percent));
    }

    private ManagerPerformanceDto toPerformance(Manager manager, List<Deal> deals, LocalDate start, LocalDate end) {
        KpiMetricsDto m = KpiCalculator.calculate(deals, start, end);
        return new ManagerPerformanceDto(
                manager.getId(),
                Mappers.managerName(manager),
                manager.getDepartment() != null ? manager.getDepartment().getName() : null,
                m.revenue(), m.wonCount(), m.newDeals(), m.conversion(), m.avgCheck());
    }

    private List<StageDistributionDto> stageDistribution(List<Deal> deals) {
        Map<Integer, List<Deal>> byStage = deals.stream()
                .collect(Collectors.groupingBy(d -> d.getStage().getId(), LinkedHashMap::new, Collectors.toList()));

        return dealStageRepository.findAllByOrderByOrderIndexAsc().stream()
                .map((DealStage stage) -> {
                    List<Deal> stageDeals = byStage.getOrDefault(stage.getId(), List.of());
                    BigDecimal amount = stageDeals.stream().map(Deal::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new StageDistributionDto(stage.getId(), stage.getName(), stage.getOrderIndex(),
                            stageDeals.size(), amount);
                })
                .toList();
    }

    public static void validatePeriod(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new BusinessException("Укажите период");
        }
        if (end.isBefore(start)) {
            throw new BusinessException("Дата окончания периода раньше даты начала", "periodEnd");
        }
        if (start.plusYears(10).isBefore(end)) {
            throw new BusinessException("Период не может превышать 10 лет");
        }
    }
}
