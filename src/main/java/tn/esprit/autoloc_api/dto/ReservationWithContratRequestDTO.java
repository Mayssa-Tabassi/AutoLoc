package tn.esprit.autoloc_api.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Données nécessaires pour créer, en une seule opération, une réservation
 * et le contrat qui lui est associé.
 * Le statut de la réservation n'est pas fourni : elle est confirmée
 * dès lors qu'un contrat est signé.
 */
public record ReservationWithContratRequestDTO(
        @NotNull(message = "La date de début est obligatoire")
        LocalDate dateDebut,

        @NotNull(message = "La date de fin est obligatoire")
        LocalDate dateFin,

        @NotNull(message = "L'identifiant du véhicule est obligatoire")
        @Positive(message = "L'identifiant du véhicule doit être strictement positif")
        Long vehiculeId,

        @NotNull(message = "L'identifiant du client est obligatoire")
        @Positive(message = "L'identifiant du client doit être strictement positif")
        Long clientId,

        @NotNull(message = "La date de signature du contrat est obligatoire")
        LocalDate dateSignature,

        /** Facultatif : calculé (tarif journalier x nombre de jours) s'il est absent. */
        @PositiveOrZero(message = "Le montant total ne peut pas être négatif")
        @Digits(integer = 10, fraction = 2,
                message = "Le montant total doit avoir au plus 10 chiffres entiers et 2 décimales")
        BigDecimal montantTotal
) {
}
