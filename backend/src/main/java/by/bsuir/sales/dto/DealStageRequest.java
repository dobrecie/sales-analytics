package by.bsuir.sales.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DealStageRequest(
        @NotBlank(message = "Введите название этапа")
        @Size(max = 100, message = "Название не длиннее 100 символов")
        String name,

        @NotNull(message = "Укажите порядковый номер")
        @Min(value = 1, message = "Порядковый номер должен быть не меньше 1")
        @Max(value = 1000, message = "Порядковый номер должен быть не больше 1000")
        Integer orderIndex,

        @NotNull(message = "Укажите, является ли этап завершающим")
        Boolean isFinal,

        @NotNull(message = "Укажите, является ли этап успешным")
        Boolean isSuccess) {
}
