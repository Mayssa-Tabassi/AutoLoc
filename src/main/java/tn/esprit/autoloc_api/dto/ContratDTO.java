package tn.esprit.autoloc_api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Réponse du service d'affectation d'un contrat à une réservation.
 */
public record ContratDTO(Long idContrat, LocalDate dateSignature, BigDecimal montantTotal,
                         Boolean valide, Long reservationId) {
}
