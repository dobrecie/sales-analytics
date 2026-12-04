package by.bsuir.sales.service;

import by.bsuir.sales.dto.KpiMetricsDto;
import by.bsuir.sales.dto.ReportDto;
import by.bsuir.sales.dto.ReportRowDto;
import by.bsuir.sales.entity.Deal;
import by.bsuir.sales.entity.Manager;
import by.bsuir.sales.entity.SalesPlan;
import by.bsuir.sales.exception.BusinessException;
import by.bsuir.sales.exception.NotFoundException;
import by.bsuir.sales.repository.DealRepository;
import by.bsuir.sales.repository.ManagerRepository;
import by.bsuir.sales.repository.SalesPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Формирование отчётов за период с разбивкой по месяцам / кварталам / годам (FR-10).
 */
@Service
@RequiredArgsConstructor
public class ReportService {

    private static final String[] MONTHS = {
            "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
            "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
    };

    public enum ReportType { MONTHLY, QUARTERLY, YEARLY }

    /**
     * Отчётный интервал: start/end обрезаны по границам запрошенного периода (для факта),
     * fullStart/fullEnd — календарные границы месяца/квартала/года (для поиска плана: план на декабрь
     * должен попасть в отчёт и тогда, когда период заканчивается сегодняшним 5 декабря).
     */
    record Bucket(String key, String label, LocalDate start, LocalDate end, LocalDate fullStart, LocalDate fullEnd) {
    }

    private final DealRepository dealRepository;
    private final ManagerRepository managerRepository;
    private final SalesPlanRepository planRepository;

    @Transactional(readOnly = true)
    public ReportDto buildReport(String type, Integer managerId, LocalDate periodStart, LocalDate periodEnd) {
        KpiService.validatePeriod(periodStart, periodEnd);
        ReportType reportType = parseType(type);

        List<Manager> managers;
        List<Deal> deals;
        List<SalesPlan> plans;
        if (managerId != null) {
            managers = List.of(managerRepository.findWithDetailsById(managerId)
                    .orElseThrow(() -> new NotFoundException("Менеджер не найден")));
            deals = dealRepository.findRelevantForPeriodByManager(managerId, periodStart, periodEnd);
            plans = planRepository.findOverlappingPeriodByManager(managerId, periodStart, periodEnd);
        } else {
            deals = dealRepository.findRelevantForPeriod(periodStart, periodEnd);
            Map<Integer, Boolean> withDeals = deals.stream()
                    .collect(Collectors.toMap(d -> d.getManager().getId(), d -> true, (a, b) -> a));
            managers = managerRepository.findAllWithDetails().stream()
                    .filter(m -> Boolean.TRUE.equals(m.getIsActive()) || withDeals.containsKey(m.getId()))
                    .toList();
            plans = planRepository.findOverlappingPeriod(periodStart, periodEnd);
        }

        Map<Integer, List<Deal>> dealsByManager = deals.stream()
                .collect(Collectors.groupingBy(d -> d.getManager().getId()));

        List<ReportRowDto> rows = new ArrayList<>();
        for (Bucket bucket : buckets(reportType, periodStart, periodEnd)) {
            for (Manager manager : managers) {
                List<Deal> managerDeals = dealsByManager.getOrDefault(manager.getId(), List.of());
                rows.add(row(bucket.key(), bucket.label(), manager.getId(), Mappers.managerName(manager),
                        KpiCalculator.calculate(managerDeals, bucket.start(), bucket.end()),
                        AnalysisService.revenuePlanInside(plans, manager.getId(), bucket.fullStart(), bucket.fullEnd())));
            }
        }

        // Итоговое выполнение считаем только по интервалам, где был план, — иначе выручка
        // «бесплановых» интервалов завышала бы процент.
        BigDecimal totalPlan = rows.stream().map(ReportRowDto::revenuePlan).filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal factWithPlan = rows.stream().filter(r -> r.revenuePlan() != null).map(ReportRowDto::revenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        KpiMetricsDto totalMetrics = KpiCalculator.calculate(deals, periodStart, periodEnd);
        ReportRowDto totals = new ReportRowDto("TOTAL", "Итого", null, "Все менеджеры",
                totalMetrics.newDeals(), totalMetrics.wonCount(), totalMetrics.lostCount(), totalMetrics.revenue(),
                totalMetrics.avgCheck(), totalMetrics.conversion(),
                totalPlan.signum() > 0 ? totalPlan : null,
                totalPlan.signum() > 0 ? KpiCalculator.completionPercent(totalPlan, factWithPlan) : null);

        return new ReportDto(reportType.name(), periodStart, periodEnd, rows, totals);
    }

    static ReportType parseType(String type) {
        if (type == null || type.isBlank()) {
            return ReportType.MONTHLY;
        }
        try {
            return ReportType.valueOf(type.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Тип отчёта должен быть monthly, quarterly или yearly", "type");
        }
    }

    static List<Bucket> buckets(ReportType type, LocalDate start, LocalDate end) {
        List<Bucket> result = new ArrayList<>();
        LocalDate cursor = switch (type) {
            case MONTHLY -> start.withDayOfMonth(1);
            case QUARTERLY -> LocalDate.of(start.getYear(), ((start.getMonthValue() - 1) / 3) * 3 + 1, 1);
            case YEARLY -> start.withDayOfYear(1);
        };
        while (!cursor.isAfter(end)) {
            LocalDate next = switch (type) {
                case MONTHLY -> cursor.plusMonths(1);
                case QUARTERLY -> cursor.plusMonths(3);
                case YEARLY -> cursor.plusYears(1);
            };
            int quarter = (cursor.getMonthValue() - 1) / 3 + 1;
            String key = switch (type) {
                case MONTHLY -> String.format("%d-%02d", cursor.getYear(), cursor.getMonthValue());
                case QUARTERLY -> cursor.getYear() + "-Q" + quarter;
                case YEARLY -> String.valueOf(cursor.getYear());
            };
            String label = switch (type) {
                case MONTHLY -> MONTHS[cursor.getMonthValue() - 1] + " " + cursor.getYear();
                case QUARTERLY -> quarter + " кв. " + cursor.getYear();
                case YEARLY -> cursor.getYear() + " г.";
            };
            result.add(new Bucket(key, label,
                    KpiCalculator.max(cursor, start),
                    KpiCalculator.min(next.minusDays(1), end),
                    cursor, next.minusDays(1)));
            cursor = next;
        }
        return result;
    }

    private static ReportRowDto row(String key, String label, Integer managerId, String managerName,
                                    KpiMetricsDto m, BigDecimal revenuePlan) {
        return new ReportRowDto(key, label, managerId, managerName,
                m.newDeals(), m.wonCount(), m.lostCount(), m.revenue(), m.avgCheck(), m.conversion(),
                revenuePlan, KpiCalculator.completionPercent(revenuePlan, m.revenue()));
    }
}
