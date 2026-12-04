package by.bsuir.sales.dto;

import jakarta.validation.constraints.NotNull;
import by.bsuir.sales.validation.NotFutureDate;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ManagerRequest(
        Integer departmentId,

        @Size(max = 100, message = "Должность не длиннее 100 символов")
        String position,

        @NotFutureDate(message = "Дата приёма не может быть в будущем")
        LocalDate hireDate,

        @NotNull(message = "Укажите статус")
        Boolean isActive) {
}
