package by.bsuir.sales.controller;

import by.bsuir.sales.dto.PlanDto;
import by.bsuir.sales.dto.PlanRequest;
import by.bsuir.sales.service.PlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** Планы продаж. Доступ — только HEAD. */
@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    /** Планы, период которых пересекается с [periodStart; periodEnd] (оба параметра необязательны). */
    @GetMapping
    public List<PlanDto> getPlans(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodStart,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodEnd,
            @RequestParam(required = false) Integer managerId) {
        return planService.getPlans(periodStart, periodEnd, managerId);
    }

    @GetMapping("/{id}")
    public PlanDto getPlan(@PathVariable Integer id) {
        return planService.getPlan(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlanDto create(@Valid @RequestBody PlanRequest request) {
        return planService.create(request);
    }

    @PutMapping("/{id}")
    public PlanDto update(@PathVariable Integer id, @Valid @RequestBody PlanRequest request) {
        return planService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        planService.delete(id);
    }
}
