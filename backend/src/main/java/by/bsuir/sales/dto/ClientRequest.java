package by.bsuir.sales.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClientRequest(
        @NotBlank(message = "Введите название клиента")
        @Size(max = 200, message = "Название не длиннее 200 символов")
        String name,

        @Pattern(regexp = "^$|^\\d{9}$", message = "УНП должен состоять из 9 цифр")
        String unp,

        @Size(max = 255, message = "Контактная информация не длиннее 255 символов")
        String contactInfo,

        /* Ответственный менеджер (необязательно) */
        Integer managerId) {
}
