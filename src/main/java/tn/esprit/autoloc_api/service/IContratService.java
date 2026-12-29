package tn.esprit.autoloc_api.service;

import java.time.LocalDate;
import java.util.List;
import tn.esprit.autoloc_api.dto.ContratDTO;
import tn.esprit.autoloc_api.dto.ContratRequestDTO;
import tn.esprit.autoloc_api.dto.ContratResponseDTO;

public interface IContratService {

    ContratResponseDTO create(ContratRequestDTO contrat);

    ContratResponseDTO findById(Long id);

    List<ContratResponseDTO> findAll();
    List<ContratResponseDTO> findByClient(String nom, String prenom);
    ContratResponseDTO update(Long id, ContratRequestDTO contrat);
    List<ContratResponseDTO> findContratsArrivantAEcheance(
            LocalDate debut,
            LocalDate fin
    );
    void deleteById(Long id);

    /** Crée un contrat pour l'unique réservation (sans contrat) couvrant ces dates. */
    ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);
}
