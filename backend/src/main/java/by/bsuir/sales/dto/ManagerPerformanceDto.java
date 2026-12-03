package by.bsuir.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ManagerPerformanceDto {
    private String managerName;
    private BigDecimal revenue;
    private Long dealsCount;
    private Double conversionRate;
}