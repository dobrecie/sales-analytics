package by.bsuir.sales.repository;

import by.bsuir.sales.entity.Deal;
import by.bsuir.sales.entity.DealStageHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DealStageHistoryRepository extends JpaRepository<DealStageHistory, Integer> {
    List<DealStageHistory> findByDealOrderByChangedAtDesc(Deal deal);
}