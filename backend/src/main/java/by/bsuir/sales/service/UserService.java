package by.bsuir.sales.service;

import by.bsuir.sales.dto.CreateUserRequest;
import by.bsuir.sales.entity.Role;
import by.bsuir.sales.repository.RoleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import by.bsuir.sales.dto.CreateUserRequest;
import by.bsuir.sales.dto.UserDto;
import by.bsuir.sales.entity.User;
import by.bsuir.sales.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public UserDto toggleActive(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        user.setIsActive(!user.getIsActive());
        return toDto(userRepository.save(user));
    }

    private UserDto toDto(User user) {
        return new UserDto(
                user.getId(),
                user.getLogin(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().getName(),
                user.getIsActive());
    }

    @Transactional
    public UserDto createUser(CreateUserRequest request) {
        // Проверка уникальности логина
        if (userRepository.existsByLogin(request.getLogin())) {
            throw new RuntimeException("Логин уже занят");
        }

        // Поиск роли
        Role role = roleRepository.findByName(request.getRole())
                .orElseThrow(() -> new RuntimeException("Роль не найдена: " + request.getRole()));

        // Создание пользователя
        User user = new User();
        user.setLogin(request.getLogin());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setRole(role);
        user.setIsActive(true);

        return toDto(userRepository.save(user));
    }
}