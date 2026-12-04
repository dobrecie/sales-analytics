package by.bsuir.sales.repository;

import by.bsuir.sales.entity.Manager;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ManagerRepository extends JpaRepository<Manager, Integer> {

    String WITH_DETAILS = "SELECT m FROM Manager m JOIN FETCH m.user u LEFT JOIN FETCH m.department ";

    Optional<Manager> findByUserId(Integer userId);

    @Query(WITH_DETAILS + "ORDER BY u.fullName")
    List<Manager> findAllWithDetails();

    @Query(WITH_DETAILS + "WHERE m.isActive = true ORDER BY u.fullName")
    List<Manager> findActiveWithDetails();

    @Query(WITH_DETAILS + "WHERE m.id = :id")
    Optional<Manager> findWithDetailsById(@Param("id") Integer id);

    boolean existsByDepartmentId(Integer departmentId);
}
