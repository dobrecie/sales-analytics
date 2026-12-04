package by.bsuir.sales.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthRequest(
        @NotBlank(message = "Введите логин") String login,
        @NotBlank(message = "Введите пароль") String password) {
}
