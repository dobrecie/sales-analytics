package by.bsuir.sales.repository;

import by.bsuir.sales.entity.Client;
import by.bsuir.sales.entity.Manager;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Integer> {
    List<Client> findByManager(Manager manager);

    Optional<Client> findByName(String name);
}