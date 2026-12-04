package by.bsuir.sales.controller;

import by.bsuir.sales.dto.DashboardDto;
import by.bsuir.sales.dto.ManagerKpiDto;
import by.bsuir.sales.security.CurrentUserService;
import by.bsuir.sales.service.KpiService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class KpiController {

    private final KpiService kpiService;
    private final CurrentUserService currentUserService;

    /** Аналитическая панель (HEAD). По умолчанию — с начала года по сегодня. */
    @GetMapping("/dashboard")
    public DashboardDto getDashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodStart,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodEnd) {
        LocalDate end = periodEnd != null ? periodEnd : LocalDate.now();
        LocalDate start = periodStart != null ? periodStart : end.withDayOfYear(1);
        return kpiService.getDashboard(start, end);
    }

    /** Личные KPI менеджера. Менеджер видит только свои, руководитель — любого. */
    @GetMapping("/manager/{managerId}/kpi")
    public ManagerKpiDto getManagerKpi(
            @PathVariable Integer managerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodStart,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodEnd) {
        currentUserService.checkManagerAccess(managerId);
        LocalDate end = periodEnd != null ? periodEnd : LocalDate.now();
        LocalDate start = periodStart != null ? periodStart : end.withDayOfYear(1);
        return kpiService.getManagerKpi(managerId, start, end);
    }
}
