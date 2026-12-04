package by.bsuir.sales.security;

import by.bsuir.sales.entity.Manager;
import by.bsuir.sales.exception.BusinessException;
import by.bsuir.sales.repository.ManagerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Доступ к текущему аутентифицированному пользователю.
 */
@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final ManagerRepository managerRepository;

    public AuthUser get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthUser user)) {
            throw new AuthenticationCredentialsNotFoundException("Требуется авторизация");
        }
        return user;
    }

    /**
     * Запись менеджера для текущего пользователя с ролью MANAGER.
     */
    public Manager requireCurrentManager() {
        AuthUser user = get();
        if (!user.isManager()) {
            throw new AccessDeniedException("Операция доступна только менеджеру");
        }
        return managerRepository.findByUserId(user.id())
                .orElseThrow(() -> new BusinessException(
                        "Учётная запись не привязана к менеджеру. Обратитесь к администратору"));
    }

    /**
     * Проверяет, что текущий пользователь может просматривать данные указанного менеджера:
     * руководитель — любого, менеджер — только свои.
     */
    public void checkManagerAccess(Integer managerId) {
        AuthUser user = get();
        if (user.isHead()) {
            return;
        }
        if (user.isManager() && requireCurrentManager().getId().equals(managerId)) {
            return;
        }
        throw new AccessDeniedException("Нет доступа к данным другого менеджера");
    }
}
