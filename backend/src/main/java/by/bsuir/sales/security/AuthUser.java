package by.bsuir.sales.security;

/**
 * Аутентифицированный пользователь, который кладётся в SecurityContext.
 * Это лёгкий неизменяемый объект: в контексте безопасности не хранятся JPA-сущности
 * (иначе — LazyInitializationException и утечка хеша пароля).
 */
public record AuthUser(Integer id, String login, String role) {

    public boolean isHead() {
        return "HEAD".equals(role);
    }

    public boolean isManager() {
        return "MANAGER".equals(role);
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}
