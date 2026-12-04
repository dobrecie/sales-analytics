package by.bsuir.sales.config;

import by.bsuir.sales.entity.Department;
import by.bsuir.sales.entity.Manager;
import by.bsuir.sales.entity.Role;
import by.bsuir.sales.entity.User;
import by.bsuir.sales.repository.DepartmentRepository;
import by.bsuir.sales.repository.ManagerRepository;
import by.bsuir.sales.repository.RoleRepository;
import by.bsuir.sales.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Создаёт базовые учётные записи (admin / head / manager, пароль password123), если их нет.
 * Справочники (роли, подразделения, этапы, виды KPI) заполняются миграциями Flyway.
 */
@Slf4j
@Order(1)
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    public static final String DEFAULT_PASSWORD = "password123";

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final ManagerRepository managerRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        Role adminRole = role("ADMIN");
        Role headRole = role("HEAD");
        Role managerRole = role("MANAGER");
        Department corporate = department("Отдел корпоративных продаж");

        createUserIfMissing("admin", "Администратор Системы", "admin@sales.by", adminRole);
        createUserIfMissing("head", "Ковалёв Сергей Николаевич", "head@sales.by", headRole);
        User managerUser = createUserIfMissing("manager", "Иванов Иван Петрович", "ivanov@sales.by", managerRole);
        ensureManager(managerUser, corporate, "Ведущий менеджер по продажам", LocalDate.now().minusYears(3));
    }

    Role role(String name) {
        return roleRepository.findByName(name).orElseGet(() -> {
            Role role = new Role();
            role.setName(name);
            return roleRepository.save(role);
        });
    }

    Department department(String name) {
        return departmentRepository.findByName(name).orElseGet(() -> {
            Department department = new Department();
            department.setName(name);
            return departmentRepository.save(department);
        });
    }

    User createUserIfMissing(String login, String fullName, String email, Role role) {
        return userRepository.findByLogin(login).orElseGet(() -> {
            User user = new User();
            user.setLogin(login);
            user.setPasswordHash(passwordEncoder.encode(DEFAULT_PASSWORD));
            user.setFullName(fullName);
            user.setEmail(email);
            user.setRole(role);
            user.setIsActive(true);
            log.info("Создан пользователь {} ({})", login, role.getName());
            return userRepository.save(user);
        });
    }

    Manager ensureManager(User user, Department department, String position, LocalDate hireDate) {
        return managerRepository.findByUserId(user.getId()).orElseGet(() -> {
            Manager manager = new Manager();
            manager.setUser(user);
            manager.setDepartment(department);
            manager.setPosition(position);
            manager.setHireDate(hireDate);
            manager.setIsActive(true);
            return managerRepository.save(manager);
        });
    }
}
