package by.bsuir.sales.service;

import by.bsuir.sales.dto.CreateUserRequest;
import by.bsuir.sales.dto.UpdateUserRequest;
import by.bsuir.sales.dto.UserDto;
import by.bsuir.sales.entity.Department;
import by.bsuir.sales.entity.Manager;
import by.bsuir.sales.entity.Role;
import by.bsuir.sales.entity.User;
import by.bsuir.sales.exception.BusinessException;
import by.bsuir.sales.exception.NotFoundException;
import by.bsuir.sales.repository.DepartmentRepository;
import by.bsuir.sales.repository.ManagerRepository;
import by.bsuir.sales.repository.RoleRepository;
import by.bsuir.sales.repository.UserRepository;
import by.bsuir.sales.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Управление учётными записями (администратор).
 * Пользователь с ролью MANAGER автоматически получает запись в таблице managers.
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private static final String MANAGER_ROLE = "MANAGER";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ManagerRepository managerRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        Map<Integer, Manager> managersByUser = managerRepository.findAllWithDetails().stream()
                .collect(Collectors.toMap(m -> m.getUser().getId(), Function.identity()));
        return userRepository.findAllWithRole().stream()
                .map(u -> toDto(u, managersByUser.get(u.getId())))
                .toList();
    }

    @Transactional
    public UserDto createUser(CreateUserRequest request) {
        String login = request.login().trim();
        if (userRepository.existsByLogin(login)) {
            throw BusinessException.conflict("Логин «" + login + "» уже занят", "login");
        }
        Role role = loadRole(request.role());

        User user = new User();
        user.setLogin(login);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setEmail(blankToNull(request.email()));
        user.setRole(role);
        user.setIsActive(true);
        user = userRepository.save(user);

        Manager manager = syncManager(user, request.departmentId(), request.position(), true);
        return toDto(user, manager);
    }

    @Transactional
    public UserDto updateUser(Integer id, UpdateUserRequest request) {
        User user = userRepository.findWithRoleById(id)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));

        if (user.getId().equals(currentUserService.get().id()) && !"ADMIN".equals(request.role())) {
            throw new BusinessException("Нельзя снять с себя роль администратора", "role");
        }

        boolean becameManager = !MANAGER_ROLE.equals(user.getRole().getName()) && MANAGER_ROLE.equals(request.role());
        user.setFullName(request.fullName().trim());
        user.setEmail(blankToNull(request.email()));
        user.setRole(loadRole(request.role()));
        if (request.password() != null && !request.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        user = userRepository.save(user);

        Manager manager = syncManager(user, request.departmentId(), request.position(), becameManager);
        return toDto(user, manager);
    }

    /** SEC-4: блокировка / разблокировка учётной записи. */
    @Transactional
    public UserDto toggleActive(Integer id) {
        User user = userRepository.findWithRoleById(id)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
        if (user.getId().equals(currentUserService.get().id())) {
            throw new BusinessException("Нельзя заблокировать собственную учётную запись");
        }
        user.setIsActive(!Boolean.TRUE.equals(user.getIsActive()));
        user = userRepository.save(user);

        // Заблокированный сотрудник не должен предлагаться в списках менеджеров и попадать в расчёты
        Manager manager = managerRepository.findByUserId(user.getId()).orElse(null);
        if (manager != null) {
            manager.setIsActive(user.getIsActive() && MANAGER_ROLE.equals(user.getRole().getName()));
            managerRepository.save(manager);
        }
        return toDto(user, manager);
    }

    /**
     * Приводит запись менеджера в соответствие с ролью пользователя:
     * роль MANAGER — запись создаётся (и активируется, только если роль назначена сейчас — иначе
     * деактивацию из справочника «Менеджеры» не отменяет обычное редактирование), иная роль — деактивируется.
     */
    private Manager syncManager(User user, Integer departmentId, String position, boolean activate) {
        Manager manager = managerRepository.findByUserId(user.getId()).orElse(null);
        boolean isManagerRole = MANAGER_ROLE.equals(user.getRole().getName());

        if (!isManagerRole) {
            if (manager != null && Boolean.TRUE.equals(manager.getIsActive())) {
                manager.setIsActive(false);
                managerRepository.save(manager);
            }
            return manager;
        }

        if (manager == null) {
            manager = new Manager();
            manager.setUser(user);
            manager.setHireDate(LocalDate.now());
            manager.setPosition("Менеджер по продажам");
            activate = true;
        }
        if (activate) {
            manager.setIsActive(Boolean.TRUE.equals(user.getIsActive()));
        }
        if (departmentId != null) {
            Department department = departmentRepository.findById(departmentId)
                    .orElseThrow(() -> new NotFoundException("Подразделение не найдено"));
            manager.setDepartment(department);
        }
        if (position != null && !position.isBlank()) {
            manager.setPosition(position.trim());
        } else if (manager.getId() != null) {
            manager.setPosition(null); // очистка поля «Должность» при редактировании
        }
        return managerRepository.save(manager);
    }

    private Role loadRole(String name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new BusinessException("Роль не найдена: " + name, "role"));
    }

    /** SEC-2: в DTO нет пароля и его хеша. */
    private UserDto toDto(User user, Manager manager) {
        boolean hasManager = manager != null && MANAGER_ROLE.equals(user.getRole().getName());
        Department department = hasManager ? manager.getDepartment() : null;
        return new UserDto(
                user.getId(),
                user.getLogin(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().getName(),
                user.getIsActive(),
                hasManager ? manager.getId() : null,
                department != null ? department.getId() : null,
                department != null ? department.getName() : null,
                hasManager ? manager.getPosition() : null);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
