package by.bsuir.sales.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Перевод сделки на другой этап.
 *
 * @param closedDate дата закрытия при переводе на завершающий этап (по умолчанию — сегодня)
 */
public record ChangeStageRequest(
        @NotNull(message = "Выберите этап")
        Integer stageId,

        @Size(max = 500, message = "Комментарий не длиннее 500 символов")
        String comment,

        @PastOrPresent(message = "Дата закрытия не может быть в будущем")
        LocalDate closedDate) {
}
