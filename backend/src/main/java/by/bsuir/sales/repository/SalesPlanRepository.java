package by.bsuir.sales.repository;

import by.bsuir.sales.entity.SalesPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SalesPlanRepository extends JpaRepository<SalesPlan, Integer> {

    String WITH_DETAILS = "SELECT p FROM SalesPlan p " +
            "JOIN FETCH p.manager m " +
            "JOIN FETCH m.user " +
            "JOIN FETCH p.kpiType ";

    /** Планы, период которых пересекается с [start; end]. */
    @Query(WITH_DETAILS + "WHERE p.startDate <= :end AND p.endDate >= :start " +
            "ORDER BY p.startDate DESC, m.id, p.kpiType.id")
    List<SalesPlan> findOverlappingPeriod(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query(WITH_DETAILS + "WHERE m.id = :managerId AND p.startDate <= :end AND p.endDate >= :start " +
            "ORDER BY p.startDate DESC, p.kpiType.id")
    List<SalesPlan> findOverlappingPeriodByManager(@Param("managerId") Integer managerId,
                                                   @Param("start") LocalDate start,
                                                   @Param("end") LocalDate end);

    @Query(WITH_DETAILS + "WHERE p.id = :id")
    Optional<SalesPlan> findWithDetailsById(@Param("id") Integer id);

    /** Проверка пересечения периодов планов одного менеджера по одному показателю. */
    @Query("SELECT COUNT(p) FROM SalesPlan p " +
            "WHERE p.manager.id = :managerId AND p.kpiType.id = :kpiTypeId " +
            "AND p.startDate <= :endDate AND p.endDate >= :startDate " +
            "AND p.id <> :excludeId")
    long countOverlappingPlans(@Param("managerId") Integer managerId,
                               @Param("kpiTypeId") Integer kpiTypeId,
                               @Param("startDate") LocalDate startDate,
                               @Param("endDate") LocalDate endDate,
                               @Param("excludeId") Integer excludeId);

    boolean existsByKpiTypeId(Integer kpiTypeId);

    boolean existsByManagerId(Integer managerId);
}
