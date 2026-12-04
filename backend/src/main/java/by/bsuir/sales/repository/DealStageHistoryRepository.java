package by.bsuir.sales.repository;

import by.bsuir.sales.entity.DealStageHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DealStageHistoryRepository extends JpaRepository<DealStageHistory, Integer> {

    @Query("SELECT h FROM DealStageHistory h " +
            "JOIN FETCH h.stage " +
            "LEFT JOIN FETCH h.fromStage " +
            "LEFT JOIN FETCH h.changedByUser " +
            "WHERE h.deal.id = :dealId " +
            "ORDER BY h.changedAt DESC, h.id DESC")
    List<DealStageHistory> findByDealIdWithDetails(@Param("dealId") Integer dealId);

    @Modifying
    @Query("DELETE FROM DealStageHistory h WHERE h.deal.id = :dealId")
    void deleteByDealId(@Param("dealId") Integer dealId);

    boolean existsByStageIdOrFromStageId(Integer stageId, Integer fromStageId);
}
