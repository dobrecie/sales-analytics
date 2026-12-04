package by.bsuir.sales.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DepartmentRequest(
        @NotBlank(message = "Введите название подразделения")
        @Size(max = 100, message = "Название не длиннее 100 символов")
        String name) {
}
