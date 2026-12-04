package by.bsuir.sales.controller;

import by.bsuir.sales.dto.AnalysisDto;
import by.bsuir.sales.dto.KpiResultDto;
import by.bsuir.sales.service.AnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** Анализ «план/факт» и фиксация результатов KPI. Доступ — только HEAD. */
@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
public class AnalysisController {

    private final AnalysisService analysisService;

    @GetMapping
    public AnalysisDto analyze(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodStart,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodEnd,
            @RequestParam(required = false) Integer managerId) {
        return analysisService.analyze(periodStart, periodEnd, managerId);
    }

    @GetMapping("/snapshots")
    public List<KpiResultDto> getSnapshots() {
        return analysisService.getSnapshots();
    }

    @PostMapping("/snapshots")
    @ResponseStatus(HttpStatus.CREATED)
    public List<KpiResultDto> saveSnapshot(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodStart,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodEnd) {
        return analysisService.saveSnapshot(periodStart, periodEnd);
    }

    @DeleteMapping("/snapshots/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSnapshot(@PathVariable Integer id) {
        analysisService.deleteSnapshot(id);
    }
}
