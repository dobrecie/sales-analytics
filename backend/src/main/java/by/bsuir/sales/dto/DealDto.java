package by.bsuir.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
public class DealDto {
    private Integer id;
    private String name;
    private String clientName;
    private String managerName;
    private BigDecimal amount;
    private String stageName;
    private LocalDate createdDate;
    private LocalDate closedDate;
}