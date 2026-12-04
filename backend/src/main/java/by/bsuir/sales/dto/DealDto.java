package by.bsuir.sales.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DealDto(
        Integer id,
        String name,
        Integer clientId,
        String clientName,
        Integer managerId,
        String managerName,
        BigDecimal amount,
        Integer stageId,
        String stageName,
        Integer stageOrder,
        Boolean stageFinal,
        Boolean stageSuccess,
        LocalDate createdDate,
        LocalDate closedDate) {
}
