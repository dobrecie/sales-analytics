package by.bsuir.sales.repository;

import by.bsuir.sales.entity.Deal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DealRepository extends JpaRepository<Deal, Integer> {

    String WITH_DETAILS = "SELECT d FROM Deal d " +
            "JOIN FETCH d.client " +
            "JOIN FETCH d.stage " +
            "JOIN FETCH d.manager m " +
            "JOIN FETCH m.user ";

    @Query(WITH_DETAILS + "ORDER BY d.createdDate DESC, d.id DESC")
    List<Deal> findAllWithDetails();

    @Query(WITH_DETAILS + "WHERE m.id = :managerId ORDER BY d.createdDate DESC, d.id DESC")
    List<Deal> findAllWithDetailsByManagerId(@Param("managerId") Integer managerId);

    @Query(WITH_DETAILS + "WHERE d.id = :id")
    Optional<Deal> findWithDetailsById(@Param("id") Integer id);

    /**
     * Сделки, которые могут повлиять на KPI периода: созданные в периоде
     * либо закрытые в периоде (или позже — такие отфильтровываются при расчёте).
     */
    @Query(WITH_DETAILS + "WHERE d.createdDate <= :end " +
            "AND (d.createdDate >= :start OR d.closedDate >= :start)")
    List<Deal> findRelevantForPeriod(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query(WITH_DETAILS + "WHERE m.id = :managerId AND d.createdDate <= :end " +
            "AND (d.createdDate >= :start OR d.closedDate >= :start)")
    List<Deal> findRelevantForPeriodByManager(@Param("managerId") Integer managerId,
                                              @Param("start") LocalDate start,
                                              @Param("end") LocalDate end);

    boolean existsByClientId(Integer clientId);

    boolean existsByStageId(Integer stageId);

    boolean existsByManagerId(Integer managerId);
}
