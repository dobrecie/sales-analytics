package by.bsuir.sales.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record KpiTypeRequest(
        @NotBlank(message = "Введите код показателя")
        @Size(max = 50, message = "Код не длиннее 50 символов")
        @Pattern(regexp = "^[A-Z][A-Z0-9_]*$", message = "Код — латинские заглавные буквы, цифры и _")
        String code,

        @NotBlank(message = "Введите название показателя")
        @Size(max = 100, message = "Название не длиннее 100 символов")
        String name) {
}
