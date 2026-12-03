package by.bsuir.sales.repository;

import by.bsuir.sales.entity.DealStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DealStageRepository extends JpaRepository<DealStage, Integer> {
    List<DealStage> findAllByOrderByOrderIndexAsc();

    List<DealStage> findByIsFinalTrue();

    List<DealStage> findByIsFinalTrueAndIsSuccessTrue();
}