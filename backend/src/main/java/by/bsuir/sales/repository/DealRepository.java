package by.bsuir.sales.repository;

import by.bsuir.sales.entity.Deal;
import by.bsuir.sales.entity.DealStage;
import by.bsuir.sales.entity.Manager;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface DealRepository extends JpaRepository<Deal, Integer> {

    List<Deal> findByManager(Manager manager);

    List<Deal> findByManagerId(Integer managerId);

    List<Deal> findByManagerAndCreatedDateBetween(Manager manager, LocalDate start, LocalDate end);

    List<Deal> findByStage(DealStage stage);

    // Подсчёт выручки менеджера за период (только успешные сделки)
    @Query("SELECT COALESCE(SUM(d.amount), 0) FROM Deal d " +
            "WHERE d.manager = :manager " +
            "AND d.stage.isFinal = true AND d.stage.isSuccess = true " +
            "AND d.closedDate BETWEEN :start AND :end")
    BigDecimal calculateRevenue(@Param("manager") Manager manager,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);

    // Подсчёт количества успешных сделок
    @Query("SELECT COUNT(d) FROM Deal d " +
            "WHERE d.manager = :manager " +
            "AND d.stage.isFinal = true AND d.stage.isSuccess = true " +
            "AND d.closedDate BETWEEN :start AND :end")
    Long countWonDeals(@Param("manager") Manager manager,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);

    // Общее количество сделок менеджера за период
    @Query("SELECT COUNT(d) FROM Deal d " +
            "WHERE d.manager = :manager " +
            "AND (d.createdDate BETWEEN :start AND :end OR d.closedDate BETWEEN :start AND :end)")
    Long countTotalDeals(@Param("manager") Manager manager,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);
}