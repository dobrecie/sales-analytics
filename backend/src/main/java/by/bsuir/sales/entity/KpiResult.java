package by.bsuir.sales.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "kpi_results")
@Getter
@Setter
public class KpiResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id", nullable = false)
    private Manager manager;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Column(precision = 14, scale = 2)
    private BigDecimal revenue;

    @Column(name = "won_count")
    private Integer wonCount;

    @Column(name = "avg_check", precision = 14, scale = 2)
    private BigDecimal avgCheck;

    @Column(precision = 5, scale = 2)
    private BigDecimal conversion;

    @Column(name = "plan_value", precision = 14, scale = 2)
    private BigDecimal planValue;

    @Column(name = "plan_percent", precision = 5, scale = 2)
    private BigDecimal planPercent;

    @Column(precision = 14, scale = 2)
    private BigDecimal deviation;

    @Column(name = "calculated_at", nullable = false)
    private LocalDateTime calculatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "calculated_by_user_id")
    private User calculatedByUser;
}