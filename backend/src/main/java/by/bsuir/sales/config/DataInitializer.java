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
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final ManagerRepository managerRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // 1. Создаем роли (если их нет)
        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName("ADMIN");
                    return roleRepository.save(role);
                });
        Role headRole = roleRepository.findByName("HEAD")
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName("HEAD");
                    return roleRepository.save(role);
                });
        Role managerRole = roleRepository.findByName("MANAGER")
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName("MANAGER");
                    return roleRepository.save(role);
                });

        // 2. Создаем подразделение (effectively final)
        Department corpDept = departmentRepository.findById(1)
                .orElseGet(() -> {
                    Department dept = new Department();
                    dept.setName("Отдел корпоративных продаж");
                    return departmentRepository.save(dept);
                });

        // 3. Создаем пользователей (пароль для всех: "password123")
        String encodedPassword = passwordEncoder.encode("password123");

        createUserIfNotExists("admin", "Администратор Системы", "admin@sales.com", adminRole, encodedPassword);
        createUserIfNotExists("head", "Руководитель Отдела", "head@sales.com", headRole, encodedPassword);

        User managerUser = createUserIfNotExists("manager", "Менеджер Иванов", "manager@sales.com", managerRole,
                encodedPassword);

        // 4. Привязываем пользователя к менеджеру
        managerRepository.findByUserId(managerUser.getId()).ifPresentOrElse(
                m -> {
                },
                () -> {
                    Manager manager = new Manager();
                    manager.setUser(managerUser);
                    manager.setDepartment(corpDept);
                    manager.setPosition("Менеджер по продажам");
                    manager.setIsActive(true);
                    managerRepository.save(manager);
                });
    }

    private User createUserIfNotExists(String login, String fullName, String email, Role role, String password) {
        return userRepository.findByLogin(login).orElseGet(() -> {
            User user = new User();
            user.setLogin(login);
            user.setPasswordHash(password);
            user.setFullName(fullName);
            user.setEmail(email);
            user.setRole(role);
            user.setIsActive(true);
            return userRepository.save(user);
        });
    }
}