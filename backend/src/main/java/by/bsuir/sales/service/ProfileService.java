package by.bsuir.sales.service;

import by.bsuir.sales.dto.ProfileDto;
import by.bsuir.sales.dto.UpdateProfileRequest;
import by.bsuir.sales.entity.Manager;
import by.bsuir.sales.entity.User;
import by.bsuir.sales.exception.BusinessException;
import by.bsuir.sales.exception.NotFoundException;
import by.bsuir.sales.repository.ManagerRepository;
import by.bsuir.sales.repository.UserRepository;
import by.bsuir.sales.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Профиль текущего пользователя (FR-4).
 */
@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;
    private final ManagerRepository managerRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public ProfileDto getProfile() {
        return toDto(loadCurrent());
    }

    @Transactional
    public ProfileDto updateProfile(UpdateProfileRequest request) {
        User user = loadCurrent();
        user.setFullName(request.fullName().trim());
        user.setEmail(request.email() == null || request.email().isBlank() ? null : request.email().trim());

        if (request.newPassword() != null && !request.newPassword().isBlank()) {
            if (request.currentPassword() == null
                    || !passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
                throw new BusinessException("Текущий пароль указан неверно", "currentPassword");
            }
            if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
                throw new BusinessException("Новый пароль должен отличаться от текущего", "newPassword");
            }
            user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        }
        return toDto(userRepository.save(user));
    }

    private User loadCurrent() {
        return userRepository.findWithRoleById(currentUserService.get().id())
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
    }

    private ProfileDto toDto(User user) {
        Manager manager = "MANAGER".equals(user.getRole().getName())
                ? managerRepository.findByUserId(user.getId())
                    .flatMap(m -> managerRepository.findWithDetailsById(m.getId()))
                    .orElse(null)
                : null;
        return new ProfileDto(
                user.getId(),
                user.getLogin(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().getName(),
                manager != null ? manager.getId() : null,
                manager != null && manager.getDepartment() != null ? manager.getDepartment().getName() : null,
                manager != null ? manager.getPosition() : null,
                manager != null ? manager.getHireDate() : null);
    }
}
