package by.bsuir.sales.controller;

import by.bsuir.sales.dto.ReportDto;
import by.bsuir.sales.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/** Отчёты. Доступ — только HEAD. */
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    /**
     * @param type monthly | quarterly | yearly
     */
    @GetMapping
    public ReportDto getReport(
            @RequestParam(defaultValue = "monthly") String type,
            @RequestParam(required = false) Integer managerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodStart,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodEnd) {
        return reportService.buildReport(type, managerId, periodStart, periodEnd);
    }
}
