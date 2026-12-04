package by.bsuir.sales.service;

import by.bsuir.sales.dto.AuthRequest;
import by.bsuir.sales.dto.AuthResponse;
import by.bsuir.sales.entity.Manager;
import by.bsuir.sales.entity.User;
import by.bsuir.sales.repository.ManagerRepository;
import by.bsuir.sales.repository.UserRepository;
import by.bsuir.sales.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Аутентификация по логину и паролю с выдачей JWT (FR-2).
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    /** Одинаковое сообщение для «нет пользователя» и «неверный пароль» — не раскрываем существование логина. */
    private static final String BAD_CREDENTIALS = "Неверный логин или пароль";

    private final UserRepository userRepository;
    private final ManagerRepository managerRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByLogin(request.login().trim())
                .orElseThrow(() -> new BadCredentialsException(BAD_CREDENTIALS));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException(BAD_CREDENTIALS);
        }
        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new DisabledException("Учётная запись заблокирована. Обратитесь к администратору");
        }

        String role = user.getRole().getName();
        Integer managerId = "MANAGER".equals(role)
                ? managerRepository.findByUserId(user.getId()).map(Manager::getId).orElse(null)
                : null;

        return new AuthResponse(
                jwtService.generateToken(user.getLogin(), role),
                user.getId(),
                user.getLogin(),
                user.getFullName(),
                role,
                managerId);
    }
}
