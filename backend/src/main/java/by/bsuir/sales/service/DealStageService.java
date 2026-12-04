package by.bsuir.sales.service;

import by.bsuir.sales.dto.DealStageDto;
import by.bsuir.sales.dto.DealStageRequest;
import by.bsuir.sales.entity.DealStage;
import by.bsuir.sales.exception.BusinessException;
import by.bsuir.sales.exception.NotFoundException;
import by.bsuir.sales.repository.DealRepository;
import by.bsuir.sales.repository.DealStageHistoryRepository;
import by.bsuir.sales.repository.DealStageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Справочник этапов воронки продаж.
 */
@Service
@RequiredArgsConstructor
public class DealStageService {

    private final DealStageRepository stageRepository;
    private final DealRepository dealRepository;
    private final DealStageHistoryRepository historyRepository;

    @Transactional(readOnly = true)
    public List<DealStageDto> getAll() {
        return stageRepository.findAllByOrderByOrderIndexAsc().stream().map(Mappers::toDto).toList();
    }

    @Transactional
    public DealStageDto create(DealStageRequest request) {
        if (stageRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw BusinessException.conflict("Этап с таким названием уже существует", "name");
        }
        DealStage stage = new DealStage();
        apply(stage, request);
        return Mappers.toDto(stageRepository.save(stage));
    }

    @Transactional
    public DealStageDto update(Integer id, DealStageRequest request) {
        DealStage stage = load(id);
        if (stageRepository.existsByNameIgnoreCaseAndIdNot(request.name().trim(), id)) {
            throw BusinessException.conflict("Этап с таким названием уже существует", "name");
        }
        boolean finalityChanged = !stage.getIsFinal().equals(request.isFinal())
                || !stage.getIsSuccess().equals(request.isSuccess());
        if (finalityChanged && dealRepository.existsByStageId(id)) {
            throw BusinessException.conflict(
                    "Нельзя менять признаки «завершающий/успешный» у этапа, на котором есть сделки — это исказит KPI");
        }
        apply(stage, request);
        return Mappers.toDto(stageRepository.save(stage));
    }

    @Transactional
    public void delete(Integer id) {
        DealStage stage = load(id);
        if (dealRepository.existsByStageId(id) || historyRepository.existsByStageIdOrFromStageId(id, id)) {
            throw BusinessException.conflict("Нельзя удалить этап, который используется в сделках или их истории");
        }
        stageRepository.delete(stage);
    }

    private void apply(DealStage stage, DealStageRequest request) {
        if (request.isSuccess() && !request.isFinal()) {
            throw new BusinessException("Успешным может быть только завершающий этап", "isSuccess");
        }
        stage.setName(request.name().trim());
        stage.setOrderIndex(request.orderIndex());
        stage.setIsFinal(request.isFinal());
        stage.setIsSuccess(request.isSuccess());
    }

    private DealStage load(Integer id) {
        return stageRepository.findById(id).orElseThrow(() -> new NotFoundException("Этап не найден"));
    }
}
