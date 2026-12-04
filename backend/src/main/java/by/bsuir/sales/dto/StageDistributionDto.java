package by.bsuir.sales.dto;

import java.math.BigDecimal;

public record StageDistributionDto(
        Integer stageId,
        String stageName,
        Integer orderIndex,
        long count,
        BigDecimal totalAmount) {
}
