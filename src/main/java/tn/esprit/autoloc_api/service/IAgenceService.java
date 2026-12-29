package tn.esprit.autoloc_api.service;

import java.math.BigDecimal;
import java.util.List;

import tn.esprit.autoloc_api.domain.Agence;
import tn.esprit.autoloc_api.dto.AgenceResponseDTO;
import tn.esprit.autoloc_api.dto.ChiffreAffaireAgenceDTO;

public interface IAgenceService {

    AgenceResponseDTO create(Agence dto);

    AgenceResponseDTO findById(Long id);

    List<AgenceResponseDTO> findAll();
    List<AgenceResponseDTO> findAgencesAvecContratSuperieur(BigDecimal montant);
    AgenceResponseDTO update(Long id, Agence dto);
    List<ChiffreAffaireAgenceDTO> chiffreAffairesParAgence();
    void deleteById(Long id);
}
