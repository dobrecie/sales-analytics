package by.bsuir.sales.repository;

import by.bsuir.sales.entity.DealStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DealStageRepository extends JpaRepository<DealStage, Integer> {

    List<DealStage> findAllByOrderByOrderIndexAsc();

    /** Начальный этап воронки — первый незавершающий этап по порядку. */
    Optional<DealStage> findFirstByIsFinalFalseOrderByOrderIndexAsc();

    Optional<DealStage> findFirstByIsFinalTrueAndIsSuccessTrueOrderByOrderIndexAsc();

    Optional<DealStage> findFirstByIsFinalTrueAndIsSuccessFalseOrderByOrderIndexAsc();

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Integer id);
}
