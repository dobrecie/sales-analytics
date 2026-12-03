package by.bsuir.sales.service;

import by.bsuir.sales.dto.DealDto;
import by.bsuir.sales.entity.Deal;
import by.bsuir.sales.repository.DealRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DealService {

    private final DealRepository dealRepository;

    @Transactional(readOnly = true)
    public List<DealDto> getAllDeals() {
        return dealRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DealDto> getDealsByManager(Integer managerId) {
        return dealRepository.findByManagerId(managerId).stream()
                .map(this::toDto)
                .toList();
    }

    private DealDto toDto(Deal deal) {
        return new DealDto(
                deal.getId(),
                deal.getName(),
                deal.getClient() != null ? deal.getClient().getName() : null,
                deal.getManager() != null ? deal.getManager().getUser().getFullName() : null,
                deal.getAmount(),
                deal.getStage() != null ? deal.getStage().getName() : null,
                deal.getCreatedDate(),
                deal.getClosedDate());
    }
}