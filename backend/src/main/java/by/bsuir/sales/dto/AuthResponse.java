package by.bsuir.sales.dto;

/**
 * Ответ на успешный вход. Пароль/хеш никогда не возвращается (SEC-2).
 *
 * @param managerId id записи менеджера (только для роли MANAGER, иначе null)
 */
public record AuthResponse(
        String token,
        Integer userId,
        String login,
        String fullName,
        String role,
        Integer managerId) {
}
