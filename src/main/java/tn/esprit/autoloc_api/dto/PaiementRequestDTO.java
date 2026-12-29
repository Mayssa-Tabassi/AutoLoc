package tn.esprit.autoloc_api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

import tn.esprit.autoloc_api.domain.ModePaiement;

public record PaiementRequestDTO(
        @NotNull
        @Positive
        BigDecimal montant,

        @NotNull
        LocalDate datePaiement,

        @NotNull
        ModePaiement modePaiement
) {
}