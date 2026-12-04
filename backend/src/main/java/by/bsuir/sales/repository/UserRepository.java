package by.bsuir.sales.repository;

import by.bsuir.sales.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    @EntityGraph(attributePaths = "role")
    Optional<User> findByLogin(String login);

    @EntityGraph(attributePaths = "role")
    Optional<User> findWithRoleById(Integer id);

    @Query("SELECT u FROM User u JOIN FETCH u.role ORDER BY u.id")
    List<User> findAllWithRole();

    boolean existsByLogin(String login);
}
