package by.bsuir.sales.controller;

import by.bsuir.sales.dto.ManagerDto;
import by.bsuir.sales.dto.ManagerRequest;
import by.bsuir.sales.service.ManagerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Менеджеры по продажам. Чтение — все, изменение — ADMIN. */
@RestController
@RequestMapping("/api/managers")
@RequiredArgsConstructor
public class ManagerController {

    private final ManagerService managerService;

    @GetMapping
    public List<ManagerDto> getAll(@RequestParam(defaultValue = "false") boolean activeOnly) {
        return managerService.getAll(activeOnly);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ManagerDto update(@PathVariable Integer id, @Valid @RequestBody ManagerRequest request) {
        return managerService.update(id, request);
    }
}
