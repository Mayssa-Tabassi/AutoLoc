package tn.esprit.autoloc_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc_api.domain.Client;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface IClientRepository extends JpaRepository<Client, Long> {
    List<Client> findByNomIgnoreCaseAndPrenomIgnoreCase(String trim, String trim1);

    @Query("""
    SELECT c
    FROM Client c
    JOIN c.reservations r
    GROUP BY c
    ORDER BY COUNT(r) DESC
    """)
    List<Client> findTopClientsByReservations(Pageable pageable);
}