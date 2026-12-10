package tn.esprit.autoloc_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc_api.domain.Vehicule;

import java.util.Optional;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc_api.domain.CategorieVehicule;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculation(String immatriculation);

    // ===== Requête JPQL =====

    /**
     * Véhicules d'une ville et d'une catégorie, hors maintenance, sans réservation
     * (non annulée) chevauchant la période [dateDebut, dateFin].
     * Deux périodes se chevauchent si debutA <= finB ET finA >= debutB.
     */
    @Query("""
            SELECT v FROM Vehicule v
            WHERE LOWER(v.agence.ville) = LOWER(:ville)
              AND v.categorie = :categorie
              AND v.statut <> tn.esprit.autoloc_api.domain.StatutVehicule.MAINTENANCE
              AND NOT EXISTS (
                  SELECT r FROM Reservation r
                  WHERE r.vehicule = v
                    AND r.statut <> tn.esprit.autoloc_api.domain.StatutReservation.ANNULEE
                    AND r.dateDebut <= :dateFin
                    AND r.dateFin >= :dateDebut)
            ORDER BY v.idVehicule
            """)
    List<Vehicule> findVehiculesDisponibles(@Param("ville") String ville,
                                            @Param("categorie") CategorieVehicule categorie,
                                            @Param("dateDebut") LocalDate dateDebut,
                                            @Param("dateFin") LocalDate dateFin);
}
