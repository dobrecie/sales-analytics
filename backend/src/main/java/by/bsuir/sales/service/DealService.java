package by.bsuir.sales.service;

import by.bsuir.sales.dto.ChangeStageRequest;
import by.bsuir.sales.dto.DealDto;
import by.bsuir.sales.dto.DealRequest;
import by.bsuir.sales.dto.DealStageHistoryDto;
import by.bsuir.sales.entity.Client;
import by.bsuir.sales.entity.Deal;
import by.bsuir.sales.entity.DealStage;
import by.bsuir.sales.entity.DealStageHistory;
import by.bsuir.sales.entity.Manager;
import by.bsuir.sales.entity.User;
import by.bsuir.sales.exception.BusinessException;
import by.bsuir.sales.exception.NotFoundException;
import by.bsuir.sales.repository.ClientRepository;
import by.bsuir.sales.repository.DealRepository;
import by.bsuir.sales.repository.DealStageHistoryRepository;
import by.bsuir.sales.repository.DealStageRepository;
import by.bsuir.sales.repository.ManagerRepository;
import by.bsuir.sales.repository.UserRepository;
import by.bsuir.sales.security.AuthUser;
import by.bsuir.sales.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Управление сделками (FR-7).
 * Руководитель видит и редактирует все сделки, менеджер — только свои.
 * Каждое изменение этапа фиксируется в deal_stage_history.
 */
@Service
@RequiredArgsConstructor
public class DealService {

    private final DealRepository dealRepository;
    private final DealStageRepository dealStageRepository;
    private final DealStageHistoryRepository historyRepository;
    private final ClientRepository clientRepository;
    private final ManagerRepository managerRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public List<DealDto> getDeals(Integer managerIdFilter) {
        AuthUser user = currentUserService.get();
        List<Deal> deals;
        if (user.isManager()) {
            deals = dealRepository.findAllWithDetailsByManagerId(currentUserService.requireCurrentManager().getId());
        } else if (managerIdFilter != null) {
            deals = dealRepository.findAllWithDetailsByManagerId(managerIdFilter);
        } else {
            deals = dealRepository.findAllWithDetails();
        }
        return deals.stream().map(Mappers::toDto).toList();
    }

    @Transactional(readOnly = true)
    public DealDto getDeal(Integer id) {
        return Mappers.toDto(loadAccessible(id));
    }

    @Transactional
    public DealDto create(DealRequest request) {
        Manager manager = resolveManager(request.managerId());
        Client client = loadClient(request.clientId());
        DealStage initialStage = dealStageRepository.findFirstByIsFinalFalseOrderByOrderIndexAsc()
                .orElseThrow(() -> new BusinessException("В справочнике нет начального (незавершающего) этапа сделки"));

        Deal deal = new Deal();
        deal.setName(request.name().trim());
        deal.setClient(client);
        deal.setManager(manager);
        deal.setAmount(request.amount());
        deal.setStage(initialStage);
        deal.setCreatedDate(request.createdDate() != null ? request.createdDate() : LocalDate.now());
        deal = dealRepository.save(deal);

        writeHistory(deal, null, initialStage, "Сделка создана");
        return Mappers.toDto(deal);
    }

    @Transactional
    public DealDto update(Integer id, DealRequest request) {
        Deal deal = loadAccessible(id);
        AuthUser user = currentUserService.get();

        deal.setName(request.name().trim());
        deal.setClient(loadClient(request.clientId()));
        deal.setAmount(request.amount());
        if (request.createdDate() != null) {
            if (deal.getClosedDate() != null && request.createdDate().isAfter(deal.getClosedDate())) {
                throw new BusinessException("Дата создания не может быть позже даты закрытия", "createdDate");
            }
            deal.setCreatedDate(request.createdDate());
        }
        // Переназначить сделку другому менеджеру может только руководитель
        if (user.isHead() && request.managerId() != null
                && !Objects.equals(request.managerId(), deal.getManager().getId())) {
            deal.setManager(loadManager(request.managerId()));
        }
        return Mappers.toDto(dealRepository.save(deal));
    }

    @Transactional
    public void delete(Integer id) {
        Deal deal = loadAccessible(id);
        historyRepository.deleteByDealId(deal.getId());
        dealRepository.delete(deal);
    }

    /**
     * Перевод сделки на другой этап с записью в историю.
     * Переход на завершающий этап проставляет дату закрытия, возврат на открытый — сбрасывает её.
     */
    @Transactional
    public DealDto changeStage(Integer id, ChangeStageRequest request) {
        Deal deal = loadAccessible(id);
        DealStage target = dealStageRepository.findById(request.stageId())
                .orElseThrow(() -> new NotFoundException("Этап не найден"));
        DealStage current = deal.getStage();

        if (current.getId().equals(target.getId())) {
            throw new BusinessException("Сделка уже находится на этапе «" + target.getName() + "»", "stageId");
        }

        if (Boolean.TRUE.equals(target.getIsFinal())) {
            LocalDate closedDate = request.closedDate() != null ? request.closedDate() : LocalDate.now();
            if (closedDate.isBefore(deal.getCreatedDate())) {
                throw new BusinessException("Дата закрытия не может быть раньше даты создания сделки", "closedDate");
            }
            deal.setClosedDate(closedDate);
        } else {
            deal.setClosedDate(null);
        }
        deal.setStage(target);
        deal = dealRepository.save(deal);

        writeHistory(deal, current, target, blankToNull(request.comment()));
        return Mappers.toDto(deal);
    }

    @Transactional(readOnly = true)
    public List<DealStageHistoryDto> getHistory(Integer id) {
        loadAccessible(id);
        return historyRepository.findByDealIdWithDetails(id).stream()
                .map(h -> new DealStageHistoryDto(
                        h.getId(),
                        h.getFromStage() != null ? h.getFromStage().getName() : null,
                        h.getStage().getName(),
                        h.getChangedAt(),
                        h.getChangedByUser() != null ? h.getChangedByUser().getFullName() : null,
                        h.getComment()))
                .toList();
    }

    private void writeHistory(Deal deal, DealStage from, DealStage to, String comment) {
        User changedBy = userRepository.getReferenceById(currentUserService.get().id());
        DealStageHistory history = new DealStageHistory();
        history.setDeal(deal);
        history.setFromStage(from);
        history.setStage(to);
        history.setChangedAt(LocalDateTime.now());
        history.setChangedByUser(changedBy);
        history.setComment(comment);
        historyRepository.save(history);
    }

    /** Загружает сделку и проверяет, что текущий пользователь имеет к ней доступ. */
    private Deal loadAccessible(Integer id) {
        Deal deal = dealRepository.findWithDetailsById(id)
                .orElseThrow(() -> new NotFoundException("Сделка не найдена"));
        AuthUser user = currentUserService.get();
        if (user.isManager()) {
            Manager current = currentUserService.requireCurrentManager();
            if (!deal.getManager().getId().equals(current.getId())) {
                throw new AccessDeniedException("Нет доступа к сделке другого менеджера");
            }
        }
        return deal;
    }

    /** Менеджер создаёт сделки только на себя; руководитель обязан указать менеджера. */
    private Manager resolveManager(Integer requestedManagerId) {
        AuthUser user = currentUserService.get();
        if (user.isManager()) {
            Manager current = currentUserService.requireCurrentManager();
            if (!Boolean.TRUE.equals(current.getIsActive())) {
                throw new BusinessException("Ваша карточка менеджера неактивна — создавать сделки нельзя. "
                        + "Обратитесь к администратору");
            }
            return current;
        }
        if (requestedManagerId == null) {
            throw new BusinessException("Выберите менеджера", "managerId");
        }
        return loadManager(requestedManagerId);
    }

    private Manager loadManager(Integer managerId) {
        Manager manager = managerRepository.findById(managerId)
                .orElseThrow(() -> new NotFoundException("Менеджер не найден"));
        if (!Boolean.TRUE.equals(manager.getIsActive())) {
            throw new BusinessException("Менеджер неактивен", "managerId");
        }
        return manager;
    }

    private Client loadClient(Integer clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new NotFoundException("Клиент не найден"));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
