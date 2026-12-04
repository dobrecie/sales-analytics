package by.bsuir.sales.controller;

import by.bsuir.sales.dto.ChangeStageRequest;
import by.bsuir.sales.dto.DealDto;
import by.bsuir.sales.dto.DealRequest;
import by.bsuir.sales.dto.DealStageHistoryDto;
import by.bsuir.sales.service.DealService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Сделки. Доступ — HEAD (все сделки) и MANAGER (только свои). */
@RestController
@RequestMapping("/api/deals")
@RequiredArgsConstructor
public class DealController {

    private final DealService dealService;

    /** @param managerId фильтр по менеджеру (учитывается только для руководителя) */
    @GetMapping
    public List<DealDto> getDeals(@RequestParam(required = false) Integer managerId) {
        return dealService.getDeals(managerId);
    }

    @GetMapping("/{id}")
    public DealDto getDeal(@PathVariable Integer id) {
        return dealService.getDeal(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DealDto create(@Valid @RequestBody DealRequest request) {
        return dealService.create(request);
    }

    @PutMapping("/{id}")
    public DealDto update(@PathVariable Integer id, @Valid @RequestBody DealRequest request) {
        return dealService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        dealService.delete(id);
    }

    @PatchMapping("/{id}/stage")
    public DealDto changeStage(@PathVariable Integer id, @Valid @RequestBody ChangeStageRequest request) {
        return dealService.changeStage(id, request);
    }

    @GetMapping("/{id}/history")
    public List<DealStageHistoryDto> getHistory(@PathVariable Integer id) {
        return dealService.getHistory(id);
    }
}
