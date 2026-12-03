package by.bsuir.sales.controller;

import by.bsuir.sales.dto.DealDto;
import by.bsuir.sales.service.DealService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DealController {

    private final DealService dealService;

    @GetMapping("/deals")
    public ResponseEntity<List<DealDto>> getAllDeals() {
        List<DealDto> deals = dealService.getAllDeals();
        System.out.println(">>> DealController: returned " + deals.size() + " deals");
        return ResponseEntity.ok(deals);
    }

    @GetMapping("/manager/{managerId}/deals")
    public ResponseEntity<List<DealDto>> getDealsByManager(@PathVariable Integer managerId) {
        return ResponseEntity.ok(dealService.getDealsByManager(managerId));
    }
}