package tn.esprit.autoloc_api.dto;

/** Un client et son nombre de réservations. */
public record ClientReservationsDTO(Long idClient, String nom, String prenom, Long nombreReservations) {
}
