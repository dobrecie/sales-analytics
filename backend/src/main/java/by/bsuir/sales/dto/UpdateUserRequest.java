package by.bsuir.sales.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Редактирование учётной записи администратором.
 * Пароль необязателен: если передан — будет сброшен на новый.
 */
public record UpdateUserRequest(
        @NotBlank(message = "Введите ФИО")
        @Size(max = 150, message = "ФИО не длиннее 150 символов")
        String fullName,

        @Email(message = "Некорректный email")
        @Size(max = 100, message = "Email не длиннее 100 символов")
        String email,

        @NotBlank(message = "Выберите роль")
        @Pattern(regexp = "ADMIN|HEAD|MANAGER", message = "Недопустимая роль")
        String role,

        @Size(min = 6, max = 100, message = "Пароль должен содержать от 6 до 100 символов")
        String password,

        Integer departmentId,

        @Size(max = 100, message = "Должность не длиннее 100 символов")
        String position) {
}
