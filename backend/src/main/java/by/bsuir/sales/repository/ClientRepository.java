package by.bsuir.sales.repository;

import by.bsuir.sales.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClientRepository extends JpaRepository<Client, Integer> {

    @Query("SELECT c FROM Client c LEFT JOIN FETCH c.manager m LEFT JOIN FETCH m.user ORDER BY c.name")
    List<Client> findAllWithDetails();

    boolean existsByUnp(String unp);

    java.util.Optional<Client> findByUnp(String unp);

    boolean existsByUnpAndIdNot(String unp, Integer id);
}
