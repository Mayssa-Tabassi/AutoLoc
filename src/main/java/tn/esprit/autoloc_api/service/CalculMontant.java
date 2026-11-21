package tn.esprit.autoloc_api.service;

import tn.esprit.autoloc_api.domain.Vehicule;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Règle de calcul du montant d'un contrat : tarif journalier x nombre de jours (minimum 1). */
final class CalculMontant {

    private CalculMontant() {
    }

    static BigDecimal pour(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin) {
        long jours = Math.max(1, ChronoUnit.DAYS.between(dateDebut, dateFin));
        return vehicule.getTarifJournalier().multiply(BigDecimal.valueOf(jours));
    }
}
