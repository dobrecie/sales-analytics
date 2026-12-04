package by.bsuir.sales.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "Введите логин")
        @Size(min = 3, max = 50, message = "Логин должен содержать от 3 до 50 символов")
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Логин может содержать только латинские буквы, цифры, точку, дефис и подчёркивание")
        String login,

        @NotBlank(message = "Введите пароль")
        @Size(min = 6, max = 100, message = "Пароль должен содержать от 6 до 100 символов")
        String password,

        @NotBlank(message = "Введите ФИО")
        @Size(max = 150, message = "ФИО не длиннее 150 символов")
        String fullName,

        @Email(message = "Некорректный email")
        @Size(max = 100, message = "Email не длиннее 100 символов")
        String email,

        @NotBlank(message = "Выберите роль")
        @Pattern(regexp = "ADMIN|HEAD|MANAGER", message = "Недопустимая роль")
        String role,

        /* Только для роли MANAGER */
        Integer departmentId,

        @Size(max = 100, message = "Должность не длиннее 100 символов")
        String position) {
}
