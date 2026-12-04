package by.bsuir.sales.service;

import by.bsuir.sales.dto.ManagerDto;
import by.bsuir.sales.dto.ManagerRequest;
import by.bsuir.sales.entity.Manager;
import by.bsuir.sales.exception.BusinessException;
import by.bsuir.sales.exception.NotFoundException;
import by.bsuir.sales.repository.DepartmentRepository;
import by.bsuir.sales.repository.ManagerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Менеджеры по продажам (связь пользователь → подразделение).
 * Записи создаются автоматически при создании пользователя с ролью MANAGER.
 */
@Service
@RequiredArgsConstructor
public class ManagerService {

    private final ManagerRepository managerRepository;
    private final DepartmentRepository departmentRepository;

    @Transactional(readOnly = true)
    public List<ManagerDto> getAll(boolean activeOnly) {
        List<Manager> managers = activeOnly
                ? managerRepository.findActiveWithDetails()
                : managerRepository.findAllWithDetails();
        return managers.stream().map(Mappers::toDto).toList();
    }

    @Transactional
    public ManagerDto update(Integer id, ManagerRequest request) {
        Manager manager = managerRepository.findWithDetailsById(id)
                .orElseThrow(() -> new NotFoundException("Менеджер не найден"));
        if (request.isActive() && !"MANAGER".equals(manager.getUser().getRole().getName())) {
            throw new BusinessException("Нельзя активировать менеджера: у пользователя не роль «Менеджер»", "isActive");
        }
        manager.setDepartment(request.departmentId() == null ? null
                : departmentRepository.findById(request.departmentId())
                    .orElseThrow(() -> new NotFoundException("Подразделение не найдено")));
        manager.setPosition(request.position() == null || request.position().isBlank()
                ? null : request.position().trim());
        manager.setHireDate(request.hireDate());
        manager.setIsActive(request.isActive());
        return Mappers.toDto(managerRepository.save(manager));
    }
}
