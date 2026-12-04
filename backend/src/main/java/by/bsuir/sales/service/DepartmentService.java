package by.bsuir.sales.service;

import by.bsuir.sales.dto.DepartmentDto;
import by.bsuir.sales.dto.DepartmentRequest;
import by.bsuir.sales.entity.Department;
import by.bsuir.sales.entity.Manager;
import by.bsuir.sales.exception.BusinessException;
import by.bsuir.sales.exception.NotFoundException;
import by.bsuir.sales.repository.DepartmentRepository;
import by.bsuir.sales.repository.ManagerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final ManagerRepository managerRepository;

    @Transactional(readOnly = true)
    public List<DepartmentDto> getAll() {
        Map<Integer, Long> counts = managerRepository.findAllWithDetails().stream()
                .filter(m -> m.getDepartment() != null && Boolean.TRUE.equals(m.getIsActive()))
                .collect(Collectors.groupingBy((Manager m) -> m.getDepartment().getId(), Collectors.counting()));
        return departmentRepository.findAllByOrderByNameAsc().stream()
                .map(d -> new DepartmentDto(d.getId(), d.getName(), counts.getOrDefault(d.getId(), 0L)))
                .toList();
    }

    @Transactional
    public DepartmentDto create(DepartmentRequest request) {
        String name = request.name().trim();
        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw BusinessException.conflict("Подразделение с таким названием уже существует", "name");
        }
        Department department = new Department();
        department.setName(name);
        department = departmentRepository.save(department);
        return new DepartmentDto(department.getId(), department.getName(), 0);
    }

    @Transactional
    public DepartmentDto update(Integer id, DepartmentRequest request) {
        Department department = load(id);
        String name = request.name().trim();
        if (departmentRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw BusinessException.conflict("Подразделение с таким названием уже существует", "name");
        }
        department.setName(name);
        departmentRepository.save(department);
        return getAll().stream().filter(d -> d.id().equals(id)).findFirst().orElseThrow();
    }

    @Transactional
    public void delete(Integer id) {
        Department department = load(id);
        if (managerRepository.existsByDepartmentId(id)) {
            throw BusinessException.conflict("Нельзя удалить подразделение, к которому привязаны менеджеры");
        }
        departmentRepository.delete(department);
    }

    private Department load(Integer id) {
        return departmentRepository.findById(id).orElseThrow(() -> new NotFoundException("Подразделение не найдено"));
    }
}
