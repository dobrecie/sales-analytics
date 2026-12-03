package by.bsuir.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
public class DashboardDto {
    private BigDecimal totalRevenue;
    private Long totalDeals;
    private Long wonDeals;
    private Double conversionRate;
    private BigDecimal avgCheck;
    private List<MonthlySalesDto> monthlySales;
    private List<StageDistributionDto> stageDistribution;
    private List<ManagerPerformanceDto> topManagers;
}