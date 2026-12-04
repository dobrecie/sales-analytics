package by.bsuir.sales.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Создание/редактирование сделки.
 * managerId учитывается только для руководителя; менеджер всегда работает со своими сделками.
 * createdDate необязательна — по умолчанию текущая дата.
 */
public record DealRequest(
        @NotBlank(message = "Введите название сделки")
        @Size(max = 200, message = "Название не длиннее 200 символов")
        String name,

        @NotNull(message = "Выберите клиента")
        Integer clientId,

        Integer managerId,

        @NotNull(message = "Введите сумму")
        @DecimalMin(value = "0.01", message = "Сумма должна быть больше нуля")
        @Digits(integer = 12, fraction = 2, message = "Некорректная сумма")
        BigDecimal amount,

        @PastOrPresent(message = "Дата создания не может быть в будущем")
        LocalDate createdDate) {
}
