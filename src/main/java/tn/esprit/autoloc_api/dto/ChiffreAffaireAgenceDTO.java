package tn.esprit.autoloc_api.dto;

import java.math.BigDecimal;

/** Chiffre d'affaires (somme des montants de contrats) d'une agence. */
public record ChiffreAffaireAgenceDTO(Long idAgence, String nomAgence, BigDecimal chiffreAffaires) {
}
