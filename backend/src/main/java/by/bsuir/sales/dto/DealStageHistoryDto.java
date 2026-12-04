package by.bsuir.sales.dto;

import java.time.LocalDateTime;

public record DealStageHistoryDto(
        Integer id,
        String fromStageName,
        String toStageName,
        LocalDateTime changedAt,
        String changedBy,
        String comment) {
}
