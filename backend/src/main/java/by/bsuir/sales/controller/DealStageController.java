package by.bsuir.sales.controller;

import by.bsuir.sales.dto.DealStageDto;
import by.bsuir.sales.dto.DealStageRequest;
import by.bsuir.sales.service.DealStageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Этапы воронки. Чтение — все, изменение — ADMIN. */
@RestController
@RequestMapping("/api/deal-stages")
@RequiredArgsConstructor
public class DealStageController {

    private final DealStageService stageService;

    @GetMapping
    public List<DealStageDto> getAll() {
        return stageService.getAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public DealStageDto create(@Valid @RequestBody DealStageRequest request) {
        return stageService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public DealStageDto update(@PathVariable Integer id, @Valid @RequestBody DealStageRequest request) {
        return stageService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        stageService.delete(id);
    }
}
