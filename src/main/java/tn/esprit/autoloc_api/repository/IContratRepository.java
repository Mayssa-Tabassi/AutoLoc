package tn.esprit.autoloc_api.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc_api.domain.Contrat;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends CrudRepository<Contrat, Long> {

    /**
     * Contrats valides dont la réservation se termine entre deux dates (incluses)
     * et n'est ni annulée ni déjà terminée.
     */
    @Query("""
            SELECT c FROM Contrat c
            WHERE c.valide = true
              AND c.reservation.dateFin BETWEEN :debut AND :fin
              AND c.reservation.statut NOT IN (
                  tn.esprit.autoloc_api.domain.StatutReservation.ANNULEE,
                  tn.esprit.autoloc_api.domain.StatutReservation.TERMINEE)
            ORDER BY c.reservation.dateFin
            """)
    List<Contrat> findContratsArrivantAEcheance(@Param("debut") LocalDate debut,
                                                @Param("fin") LocalDate fin);

    // ===== Requête keyword (dérivée du nom de méthode) =====

    /** Contrats d'un client : Contrat -> reservation -> client (nom et prénom). */
    List<Contrat> findByReservationClientNomIgnoreCaseAndReservationClientPrenomIgnoreCase(
            String nom, String prenom);
}
