package by.bsuir.sales.repository;

import by.bsuir.sales.entity.Manager;
import by.bsuir.sales.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ManagerRepository extends JpaRepository<Manager, Integer> {
    Optional<Manager> findByUserId(Integer userId);

    List<Manager> findByDepartment(Department department);

    List<Manager> findByIsActiveTrue();
}