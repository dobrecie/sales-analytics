package by.bsuir.sales.service;

import by.bsuir.sales.dto.AnalysisDto;
import by.bsuir.sales.dto.KpiMetricsDto;
import by.bsuir.sales.dto.KpiResultDto;
import by.bsuir.sales.dto.ManagerSummaryDto;
import by.bsuir.sales.dto.PlanDto;
import by.bsuir.sales.entity.Deal;
import by.bsuir.sales.entity.KpiResult;
import by.bsuir.sales.entity.Manager;
import by.bsuir.sales.entity.SalesPlan;
import by.bsuir.sales.exception.NotFoundException;
import by.bsuir.sales.repository.DealRepository;
import by.bsuir.sales.repository.KpiResultRepository;
import by.bsuir.sales.repository.ManagerRepository;
import by.bsuir.sales.repository.SalesPlanRepository;
import by.bsuir.sales.repository.UserRepository;
import by.bsuir.sales.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Анализ отклонений факта от плана (FR-9) и фиксация результатов расчёта KPI в kpi_results.
 */
@Service
@RequiredArgsConstructor
public class AnalysisService {

    private final SalesPlanRepository planRepository;
    private final DealRepository dealRepository;
    private final ManagerRepository managerRepository;
    private final KpiResultRepository kpiResultRepository;
    private final UserRepository userRepository;
    private final KpiService kpiService;
    private final CurrentUserService currentUserService;

    /**
     * Все планы, пересекающиеся с периодом, с фактом, отклонением и % выполнения,
     * плюс сводка по каждому менеджеру.
     */
    @Transactional(readOnly = true)
    public AnalysisDto analyze(LocalDate periodStart, LocalDate periodEnd, Integer managerId) {
        KpiService.validatePeriod(periodStart, periodEnd);

        List<SalesPlan> plans = managerId != null
                ? planRepository.findOverlappingPeriodByManager(managerId, periodStart, periodEnd)
                : planRepository.findOverlappingPeriod(periodStart, periodEnd);
        List<PlanDto> rows = kpiService.evaluatePlans(plans).stream()
                .sorted(Comparator.comparing(PlanDto::managerName)
                        .thenComparing(PlanDto::startDate)
                        .thenComparing(PlanDto::kpiTypeId))
                .toList();

        Map<Integer, List<PlanDto>> byManager = rows.stream()
                .collect(Collectors.groupingBy(PlanDto::managerId, LinkedHashMap::new, Collectors.toList()));

        List<ManagerSummaryDto> managers = new ArrayList<>();
        byManager.forEach((id, managerRows) -> {
            BigDecimal avg = average(managerRows);
            managers.add(new ManagerSummaryDto(
                    id,
                    managerRows.getFirst().managerName(),
                    managerRows.size(),
                    (int) managerRows.stream().filter(r -> KpiCalculator.STATUS_SUCCESS.equals(r.status())).count(),
                    avg,
                    KpiCalculator.status(avg)));
        });
        managers.sort(Comparator.comparing(ManagerSummaryDto::avgCompletion,
                Comparator.nullsLast(Comparator.reverseOrder())));

        int completed = (int) rows.stream().filter(r -> KpiCalculator.STATUS_SUCCESS.equals(r.status())).count();
        return new AnalysisDto(periodStart, periodEnd, rows.size(), completed, average(rows), rows, managers);
    }

    /**
     * Фиксирует результаты расчёта KPI всех активных менеджеров за период в таблицу kpi_results.
     * Плановое значение — сумма планов по выручке, целиком попадающих в период.
     */
    @Transactional
    public List<KpiResultDto> saveSnapshot(LocalDate periodStart, LocalDate periodEnd) {
        KpiService.validatePeriod(periodStart, periodEnd);

        Map<Integer, List<Deal>> dealsByManager = dealRepository.findRelevantForPeriod(periodStart, periodEnd)
                .stream().collect(Collectors.groupingBy(d -> d.getManager().getId()));
        List<SalesPlan> plans = planRepository.findOverlappingPeriod(periodStart, periodEnd);
        var calculatedBy = userRepository.getReferenceById(currentUserService.get().id());
        LocalDateTime now = LocalDateTime.now();

        List<KpiResult> saved = new ArrayList<>();
        for (Manager manager : managerRepository.findActiveWithDetails()) {
            KpiMetricsDto m = KpiCalculator.calculate(
                    dealsByManager.getOrDefault(manager.getId(), List.of()), periodStart, periodEnd);
            BigDecimal plan = revenuePlanInside(plans, manager.getId(), periodStart, periodEnd);

            KpiResult result = new KpiResult();
            result.setManager(manager);
            result.setPeriodStart(periodStart);
            result.setPeriodEnd(periodEnd);
            result.setRevenue(m.revenue());
            result.setWonCount((int) m.wonCount());
            result.setAvgCheck(m.avgCheck());
            result.setConversion(m.conversion());
            result.setPlanValue(plan);
            BigDecimal percent = KpiCalculator.completionPercent(plan, m.revenue());
            // Колонка plan_percent — NUMERIC(5,2): ограничиваем 999.99%
            result.setPlanPercent(percent != null ? percent.min(new BigDecimal("999.99")) : null);
            result.setDeviation(KpiCalculator.deviation(plan, m.revenue()));
            result.setCalculatedAt(now);
            result.setCalculatedByUser(calculatedBy);
            saved.add(kpiResultRepository.save(result));
        }
        return saved.stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<KpiResultDto> getSnapshots() {
        return kpiResultRepository.findAllWithDetails().stream().map(this::toDto).toList();
    }

    @Transactional
    public void deleteSnapshot(Integer id) {
        KpiResult result = kpiResultRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Запись расчёта не найдена"));
        kpiResultRepository.delete(result);
    }

    /** Сумма планов по выручке менеджера, период которых целиком лежит внутри [start; end]. */
    static BigDecimal revenuePlanInside(List<SalesPlan> plans, Integer managerId, LocalDate start, LocalDate end) {
        BigDecimal sum = plans.stream()
                .filter(p -> Objects.equals(p.getManager().getId(), managerId))
                .filter(p -> KpiCalculator.REVENUE.equals(p.getKpiType().getCode()))
                .filter(p -> !p.getStartDate().isBefore(start) && !p.getEndDate().isAfter(end))
                .map(SalesPlan::getPlanValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.signum() > 0 ? sum : null;
    }

    private static BigDecimal average(List<PlanDto> rows) {
        List<BigDecimal> values = rows.stream().map(PlanDto::completionPercent).filter(Objects::nonNull).toList();
        if (values.isEmpty()) {
            return null;
        }
        return values.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(values.size()), 2, RoundingMode.HALF_UP);
    }

    private KpiResultDto toDto(KpiResult r) {
        return new KpiResultDto(
                r.getId(),
                r.getManager().getId(),
                Mappers.managerName(r.getManager()),
                r.getPeriodStart(),
                r.getPeriodEnd(),
                r.getRevenue(),
                r.getWonCount(),
                r.getAvgCheck(),
                r.getConversion(),
                r.getPlanValue(),
                r.getPlanPercent(),
                r.getDeviation(),
                r.getCalculatedAt(),
                r.getCalculatedByUser() != null ? r.getCalculatedByUser().getFullName() : null);
    }
}
