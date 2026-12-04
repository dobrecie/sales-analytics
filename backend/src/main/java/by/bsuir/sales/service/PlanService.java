package by.bsuir.sales.service;

import by.bsuir.sales.dto.PlanDto;
import by.bsuir.sales.dto.PlanRequest;
import by.bsuir.sales.entity.KpiType;
import by.bsuir.sales.entity.Manager;
import by.bsuir.sales.entity.SalesPlan;
import by.bsuir.sales.exception.BusinessException;
import by.bsuir.sales.exception.NotFoundException;
import by.bsuir.sales.repository.KpiTypeRepository;
import by.bsuir.sales.repository.ManagerRepository;
import by.bsuir.sales.repository.SalesPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Планы продаж (FR-5). Факт и % выполнения рассчитываются автоматически (FR-6).
 */
@Service
@RequiredArgsConstructor
public class PlanService {

    private static final BigDecimal MAX_PERCENT = BigDecimal.valueOf(100);

    private final SalesPlanRepository planRepository;
    private final ManagerRepository managerRepository;
    private final KpiTypeRepository kpiTypeRepository;
    private final KpiService kpiService;

    @Transactional(readOnly = true)
    public List<PlanDto> getPlans(LocalDate periodStart, LocalDate periodEnd, Integer managerId) {
        // Без параметров — все планы; ограничение длины периода проверяем, только если период задан явно
        LocalDate start = periodStart != null ? periodStart : LocalDate.of(1900, 1, 1);
        LocalDate end = periodEnd != null ? periodEnd : LocalDate.of(2999, 12, 31);
        if (periodStart != null && periodEnd != null) {
            KpiService.validatePeriod(start, end);
        } else if (start.isAfter(end)) {
            throw new BusinessException("Дата начала периода позже даты окончания", "periodStart");
        }

        List<SalesPlan> plans = managerId != null
                ? planRepository.findOverlappingPeriodByManager(managerId, start, end)
                : planRepository.findOverlappingPeriod(start, end);
        return kpiService.evaluatePlans(plans);
    }

    @Transactional(readOnly = true)
    public PlanDto getPlan(Integer id) {
        return kpiService.evaluatePlans(List.of(load(id))).getFirst();
    }

    @Transactional
    public PlanDto create(PlanRequest request) {
        SalesPlan plan = new SalesPlan();
        apply(plan, request, -1);
        return kpiService.evaluatePlans(List.of(planRepository.save(plan))).getFirst();
    }

    @Transactional
    public PlanDto update(Integer id, PlanRequest request) {
        SalesPlan plan = load(id);
        apply(plan, request, id);
        return kpiService.evaluatePlans(List.of(planRepository.save(plan))).getFirst();
    }

    @Transactional
    public void delete(Integer id) {
        planRepository.delete(load(id));
    }

    private void apply(SalesPlan plan, PlanRequest request, Integer excludeId) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new BusinessException("Дата окончания раньше даты начала", "endDate");
        }
        Manager manager = managerRepository.findWithDetailsById(request.managerId())
                .orElseThrow(() -> new NotFoundException("Менеджер не найден"));
        KpiType kpiType = kpiTypeRepository.findById(request.kpiTypeId())
                .orElseThrow(() -> new NotFoundException("Показатель не найден"));

        if (!KpiCalculator.SUPPORTED_CODES.contains(kpiType.getCode())) {
            throw new BusinessException("Для показателя «" + kpiType.getName()
                    + "» не реализован автоматический расчёт факта", "kpiTypeId");
        }
        if (KpiCalculator.CONVERSION.equals(kpiType.getCode()) && request.planValue().compareTo(MAX_PERCENT) > 0) {
            throw new BusinessException("Плановая конверсия не может превышать 100%", "planValue");
        }
        long overlapping = planRepository.countOverlappingPlans(manager.getId(), kpiType.getId(),
                request.startDate(), request.endDate(), excludeId);
        if (overlapping > 0) {
            throw BusinessException.conflict("У менеджера уже есть план по показателю «" + kpiType.getName()
                    + "», пересекающийся с указанным периодом", "startDate");
        }

        plan.setManager(manager);
        plan.setKpiType(kpiType);
        plan.setPlanValue(request.planValue());
        plan.setStartDate(request.startDate());
        plan.setEndDate(request.endDate());
    }

    private SalesPlan load(Integer id) {
        return planRepository.findWithDetailsById(id)
                .orElseThrow(() -> new NotFoundException("План не найден"));
    }
}
