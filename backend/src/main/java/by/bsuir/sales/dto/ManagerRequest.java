package by.bsuir.sales.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ManagerRequest(
        Integer departmentId,

        @Size(max = 100, message = "Должность не длиннее 100 символов")
        String position,

        @PastOrPresent(message = "Дата приёма не может быть в будущем")
        LocalDate hireDate,

        @NotNull(message = "Укажите статус")
        Boolean isActive) {
}
