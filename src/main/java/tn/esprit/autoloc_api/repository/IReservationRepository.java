package tn.esprit.autoloc_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc_api.domain.Reservation;
import tn.esprit.autoloc_api.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);

    /** Réservations d'un statut donné dont la date de fin est strictement antérieure à la date fournie. */
    List<Reservation> findByStatutAndDateFinBefore(StatutReservation statut, LocalDate date);

    /** Le véhicule est-il encore couvert par une réservation du statut donné à la date fournie ? */
    boolean existsByVehiculeIdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
            Long idVehicule, StatutReservation statut, LocalDate dateDebut, LocalDate dateFin);

    // ===== Requête keyword (dérivée du nom de méthode) =====

    /**
     * Réservations d'un client pour un véhicule dont la date de fin est comprise
     * entre deux dates (incluses), de la plus récente à la plus ancienne.
     */
    List<Reservation> findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long idClient, Long idVehicule, LocalDate dateFinMin, LocalDate dateFinMax);
}
