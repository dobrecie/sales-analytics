package by.bsuir.sales.controller;

import by.bsuir.sales.dto.KpiTypeDto;
import by.bsuir.sales.dto.KpiTypeRequest;
import by.bsuir.sales.service.KpiTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Виды KPI. Чтение — все, изменение — ADMIN. */
@RestController
@RequestMapping("/api/kpi-types")
@RequiredArgsConstructor
public class KpiTypeController {

    private final KpiTypeService kpiTypeService;

    @GetMapping
    public List<KpiTypeDto> getAll() {
        return kpiTypeService.getAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public KpiTypeDto create(@Valid @RequestBody KpiTypeRequest request) {
        return kpiTypeService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public KpiTypeDto update(@PathVariable Integer id, @Valid @RequestBody KpiTypeRequest request) {
        return kpiTypeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        kpiTypeService.delete(id);
    }
}
