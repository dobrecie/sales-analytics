package by.bsuir.sales.repository;

import by.bsuir.sales.entity.KpiType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KpiTypeRepository extends JpaRepository<KpiType, Integer> {

    Optional<KpiType> findByCode(String code);

    List<KpiType> findAllByOrderByIdAsc();

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Integer id);
}
