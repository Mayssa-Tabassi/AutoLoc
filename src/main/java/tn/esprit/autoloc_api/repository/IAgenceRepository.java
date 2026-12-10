package tn.esprit.autoloc_api.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc_api.domain.Agence;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc_api.dto.ChiffreAffaireAgenceDTO;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    // ===== Requête keyword (dérivée du nom de méthode) =====

    /**
     * Agences ayant au moins un contrat dont le montant total dépasse le montant donné :
     * Agence -> vehicules -> reservations -> contrat -> montantTotal.
     */
    List<Agence> findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(BigDecimal montant);

    // ===== Requête JPQL =====

    /** Chiffre d'affaires par agence : somme des montants des contrats de ses véhicules. */
    @Query("""
            SELECT new tn.esprit.autoloc_api.dto.ChiffreAffaireAgenceDTO(a.idAgence, a.nom, SUM(c.montantTotal))
            FROM Agence a
            JOIN a.vehicules v
            JOIN v.reservations r
            JOIN r.contrat c
            GROUP BY a.idAgence, a.nom
            ORDER BY SUM(c.montantTotal) DESC
            """)
    List<ChiffreAffaireAgenceDTO> chiffreAffairesParAgence();
}
