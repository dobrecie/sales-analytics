package by.bsuir.sales.service;

import by.bsuir.sales.dto.KpiTypeDto;
import by.bsuir.sales.dto.KpiTypeRequest;
import by.bsuir.sales.entity.KpiType;
import by.bsuir.sales.exception.BusinessException;
import by.bsuir.sales.exception.NotFoundException;
import by.bsuir.sales.repository.KpiTypeRepository;
import by.bsuir.sales.repository.SalesPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Справочник видов KPI. Код показателя определяет формулу расчёта факта
 * (см. {@link KpiCalculator#SUPPORTED_CODES}), поэтому код используемого показателя менять нельзя.
 */
@Service
@RequiredArgsConstructor
public class KpiTypeService {

    private final KpiTypeRepository kpiTypeRepository;
    private final SalesPlanRepository planRepository;

    @Transactional(readOnly = true)
    public List<KpiTypeDto> getAll() {
        return kpiTypeRepository.findAllByOrderByIdAsc().stream().map(Mappers::toDto).toList();
    }

    @Transactional
    public KpiTypeDto create(KpiTypeRequest request) {
        if (kpiTypeRepository.existsByCode(request.code())) {
            throw BusinessException.conflict("Показатель с таким кодом уже существует", "code");
        }
        KpiType type = new KpiType();
        type.setCode(request.code());
        type.setName(request.name().trim());
        return Mappers.toDto(kpiTypeRepository.save(type));
    }

    @Transactional
    public KpiTypeDto update(Integer id, KpiTypeRequest request) {
        KpiType type = load(id);
        if (kpiTypeRepository.existsByCodeAndIdNot(request.code(), id)) {
            throw BusinessException.conflict("Показатель с таким кодом уже существует", "code");
        }
        if (!type.getCode().equals(request.code()) && planRepository.existsByKpiTypeId(id)) {
            throw BusinessException.conflict("Нельзя менять код показателя, по которому уже есть планы", "code");
        }
        type.setCode(request.code());
        type.setName(request.name().trim());
        return Mappers.toDto(kpiTypeRepository.save(type));
    }

    @Transactional
    public void delete(Integer id) {
        KpiType type = load(id);
        if (planRepository.existsByKpiTypeId(id)) {
            throw BusinessException.conflict("Нельзя удалить показатель, по которому есть планы");
        }
        kpiTypeRepository.delete(type);
    }

    private KpiType load(Integer id) {
        return kpiTypeRepository.findById(id).orElseThrow(() -> new NotFoundException("Показатель не найден"));
    }
}
