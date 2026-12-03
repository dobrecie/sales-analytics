package by.bsuir.sales.service;

import by.bsuir.sales.dto.*;
import by.bsuir.sales.entity.Deal;
import by.bsuir.sales.entity.Manager;
import by.bsuir.sales.repository.DealRepository;
import by.bsuir.sales.repository.ManagerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class KpiService {

    private final DealRepository dealRepository;
    private final ManagerRepository managerRepository;

    @Transactional(readOnly = true)
    public DashboardDto getDashboard() {
        LocalDate yearStart = LocalDate.now().withDayOfYear(1);
        LocalDate yearEnd = LocalDate.now();

        List<Deal> allDeals = dealRepository.findAll();

        // Общая выручка (только успешные сделки)
        BigDecimal totalRevenue = allDeals.stream()
                .filter(d -> d.getStage() != null && d.getStage().getIsFinal() && d.getStage().getIsSuccess())
                .map(Deal::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Long totalDeals = (long) allDeals.size();

        Long wonDeals = allDeals.stream()
                .filter(d -> d.getStage() != null && d.getStage().getIsFinal() && d.getStage().getIsSuccess())
                .count();

        Double conversionRate = totalDeals > 0 ? (wonDeals * 100.0 / totalDeals) : 0.0;

        BigDecimal avgCheck = wonDeals > 0 ? totalRevenue.divide(BigDecimal.valueOf(wonDeals), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // Продажи по месяцам
        List<MonthlySalesDto> monthlySales = getMonthlySales(allDeals);

        // Распределение по этапам
        List<StageDistributionDto> stageDistribution = getStageDistribution(allDeals);

        // Топ менеджеров
        List<ManagerPerformanceDto> topManagers = getTopManagers();

        return new DashboardDto(totalRevenue, totalDeals, wonDeals, conversionRate, avgCheck, monthlySales,
                stageDistribution, topManagers);
    }

    private List<MonthlySalesDto> getMonthlySales(List<Deal> deals) {
        Map<String, List<Deal>> dealsByMonth = deals.stream()
                .filter(d -> d.getCreatedDate() != null)
                .collect(Collectors.groupingBy(d -> d.getCreatedDate().format(DateTimeFormatter.ofPattern("yyyy-MM"))));

        return dealsByMonth.entrySet().stream()
                .map(entry -> {
                    String month = entry.getKey();
                    List<Deal> monthDeals = entry.getValue();
                    BigDecimal revenue = monthDeals.stream()
                            .filter(d -> d.getStage() != null && d.getStage().getIsFinal()
                                    && d.getStage().getIsSuccess())
                            .map(Deal::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new MonthlySalesDto(month, revenue, (long) monthDeals.size());
                })
                .sorted(Comparator.comparing(MonthlySalesDto::getMonth))
                .collect(Collectors.toList());
    }

    private List<StageDistributionDto> getStageDistribution(List<Deal> deals) {
        Map<String, List<Deal>> dealsByStage = deals.stream()
                .filter(d -> d.getStage() != null)
                .collect(Collectors.groupingBy(d -> d.getStage().getName()));

        return dealsByStage.entrySet().stream()
                .map(entry -> {
                    String stageName = entry.getKey();
                    List<Deal> stageDeals = entry.getValue();
                    BigDecimal totalAmount = stageDeals.stream()
                            .map(Deal::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new StageDistributionDto(stageName, (long) stageDeals.size(), totalAmount);
                })
                .collect(Collectors.toList());
    }

    private List<ManagerPerformanceDto> getTopManagers() {
        List<Manager> managers = managerRepository.findAll();

        return managers.stream()
                .map(manager -> {
                    List<Deal> managerDeals = dealRepository.findByManager(manager);
                    BigDecimal revenue = managerDeals.stream()
                            .filter(d -> d.getStage() != null && d.getStage().getIsFinal()
                                    && d.getStage().getIsSuccess())
                            .map(Deal::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    Long dealsCount = (long) managerDeals.size();
                    Long wonDeals = managerDeals.stream()
                            .filter(d -> d.getStage() != null && d.getStage().getIsFinal()
                                    && d.getStage().getIsSuccess())
                            .count();
                    Double conversionRate = dealsCount > 0 ? (wonDeals * 100.0 / dealsCount) : 0.0;

                    String managerName = manager.getUser() != null ? manager.getUser().getFullName() : "Неизвестный";
                    return new ManagerPerformanceDto(managerName, revenue, dealsCount, conversionRate);
                })
                .sorted((a, b) -> b.getRevenue().compareTo(a.getRevenue()))
                .collect(Collectors.toList());
    }
}