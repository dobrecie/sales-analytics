package by.bsuir.sales.repository;

import by.bsuir.sales.entity.KpiResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KpiResultRepository extends JpaRepository<KpiResult, Integer> {

    @Query("SELECT r FROM KpiResult r " +
            "JOIN FETCH r.manager m JOIN FETCH m.user " +
            "LEFT JOIN FETCH r.calculatedByUser " +
            "ORDER BY r.calculatedAt DESC, r.id DESC")
    List<KpiResult> findAllWithDetails();

    boolean existsByManagerId(Integer managerId);
}
