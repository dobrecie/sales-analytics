package by.bsuir.sales.repository;

import by.bsuir.sales.entity.Manager;
import by.bsuir.sales.entity.KpiType;
import by.bsuir.sales.entity.SalesPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SalesPlanRepository extends JpaRepository<SalesPlan, Integer> {

    List<SalesPlan> findByManager(Manager manager);

    List<SalesPlan> findByManagerAndKpiType(Manager manager, KpiType kpiType);

    // Проверка пересечения периодов (FR-12)
    @Query("SELECT COUNT(sp) FROM SalesPlan sp " +
            "WHERE sp.manager = :manager " +
            "AND sp.kpiType = :kpiType " +
            "AND sp.startDate <= :endDate AND sp.endDate >= :startDate")
    Long countOverlappingPlans(@Param("manager") Manager manager,
            @Param("kpiType") KpiType kpiType,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // Найти план на конкретный период
    @Query("SELECT sp FROM SalesPlan sp " +
            "WHERE sp.manager = :manager " +
            "AND sp.kpiType = :kpiType " +
            "AND sp.startDate <= :periodEnd AND sp.endDate >= :periodStart")
    List<SalesPlan> findPlansForPeriod(@Param("manager") Manager manager,
            @Param("kpiType") KpiType kpiType,
            @Param("periodStart") LocalDate periodStart,
            @Param("periodEnd") LocalDate periodEnd);
}