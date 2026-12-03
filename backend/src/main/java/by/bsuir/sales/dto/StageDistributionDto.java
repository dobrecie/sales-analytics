package by.bsuir.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class StageDistributionDto {
    private String stageName;
    private Long count;
    private BigDecimal totalAmount;
}