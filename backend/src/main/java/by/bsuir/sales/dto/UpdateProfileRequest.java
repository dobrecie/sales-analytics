package by.bsuir.sales.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Изменение собственного профиля (FR-4).
 * Для смены пароля обязательно указать текущий пароль.
 */
public record UpdateProfileRequest(
        @NotBlank(message = "Введите ФИО")
        @Size(max = 150, message = "ФИО не длиннее 150 символов")
        String fullName,

        @Email(message = "Некорректный email")
        @Size(max = 100, message = "Email не длиннее 100 символов")
        String email,

        String currentPassword,

        @Size(min = 6, max = 100, message = "Новый пароль должен содержать от 6 до 100 символов")
        String newPassword) {
}
