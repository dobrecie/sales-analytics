package by.bsuir.sales.service;

import by.bsuir.sales.dto.AuthRequest;
import by.bsuir.sales.dto.AuthResponse;
import by.bsuir.sales.entity.User;
import by.bsuir.sales.repository.UserRepository;
import by.bsuir.sales.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByLogin(request.getLogin())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Неверный пароль");
        }

        if (!user.getIsActive()) {
            throw new RuntimeException("Учетная запись заблокирована");
        }

        String token = jwtService.generateToken(user.getLogin(), user.getRole().getName());
        return new AuthResponse(token, user.getRole().getName(), user.getFullName());
    }
}