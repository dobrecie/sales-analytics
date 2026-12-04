package by.bsuir.sales.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PlanRequest(
        @NotNull(message = "Выберите менеджера")
        Integer managerId,

        @NotNull(message = "Выберите показатель")
        Integer kpiTypeId,

        @NotNull(message = "Введите плановое значение")
        @DecimalMin(value = "0.01", message = "Плановое значение должно быть больше нуля")
        @Digits(integer = 12, fraction = 2, message = "Некорректное плановое значение")
        BigDecimal planValue,

        @NotNull(message = "Укажите начало периода")
        LocalDate startDate,

        @NotNull(message = "Укажите конец периода")
        LocalDate endDate) {
}
