package by.bsuir.sales.repository;

import by.bsuir.sales.entity.KpiResult;
import by.bsuir.sales.entity.Manager;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface KpiResultRepository extends JpaRepository<KpiResult, Integer> {
    List<KpiResult> findByManager(Manager manager);

    List<KpiResult> findByManagerAndPeriodStartBetween(Manager manager, LocalDate start, LocalDate end);
}