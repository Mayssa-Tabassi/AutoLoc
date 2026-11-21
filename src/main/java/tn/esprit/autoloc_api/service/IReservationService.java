package tn.esprit.autoloc_api.service;

import java.util.List;
import tn.esprit.autoloc_api.dto.ReservationRequestDTO;
import tn.esprit.autoloc_api.dto.ReservationResponseDTO;
import tn.esprit.autoloc_api.dto.ReservationWithContratRequestDTO;

public interface IReservationService {

    ReservationResponseDTO create(ReservationRequestDTO dto);

    ReservationResponseDTO findById(Long id);

    List<ReservationResponseDTO> findAll();

    ReservationResponseDTO update(Long id, ReservationRequestDTO dto);

    void deleteById(Long id);

    /** Affecte la réservation au client identifié par son nom et son prénom. */
    ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom);

    /** Crée une réservation et son contrat dans une même transaction. */
    ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO);
}
