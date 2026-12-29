package tn.esprit.autoloc_api.service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc_api.domain.*;
import tn.esprit.autoloc_api.dto.VehiculeDTO;
import tn.esprit.autoloc_api.dto.VehiculeRequestDTO;
import tn.esprit.autoloc_api.exception.ConflictException;
import tn.esprit.autoloc_api.dto.VehiculeResponseDTO;
import tn.esprit.autoloc_api.exception.ResourceNotFoundException;
import tn.esprit.autoloc_api.mapper.VehiculeMapper;
import tn.esprit.autoloc_api.repository.IAgenceRepository;
import tn.esprit.autoloc_api.repository.IEquipementRepository;
import tn.esprit.autoloc_api.repository.IMaintenanceRepository;
import tn.esprit.autoloc_api.repository.IVehiculeRepository;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    @Transactional
    public VehiculeResponseDTO create(VehiculeRequestDTO dto) {
        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        vehicule.setAgence(chargerAgence(dto.agenceId()));
        vehicule.setEquipements(chargerEquipements(dto.equipementIds()));
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponseDTO findById(Long id) {
        return vehiculeMapper.toResponse(charger(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDTO> findAll() {
        return vehiculeMapper.toResponseList(vehiculeRepository.findAll());
    }

    @Override
    @Transactional
    public VehiculeResponseDTO update(Long id, VehiculeRequestDTO dto) {
        Vehicule existant = charger(id);
        vehiculeMapper.updateEntity(dto, existant);
        existant.setAgence(chargerAgence(dto.agenceId()));
        existant.setEquipements(chargerEquipements(dto.equipementIds()));
        return vehiculeMapper.toResponse(vehiculeRepository.save(existant));
    }
    @Override
    public List<Vehicule> findVehiculesDisponibles(
            String ville,
            CategorieVehicule categorie,
            LocalDate dateDebut,
            LocalDate dateFin) {

        return vehiculeRepository.findVehiculesDisponibles(
                ville, categorie, dateDebut, dateFin
        );
    }
    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Véhicule", id);
        }
        vehiculeRepository.deleteById(id);
    }

    @Override
    @Transactional
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = charger(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));

        if (vehicule.getEquipements() == null) {
            vehicule.setEquipements(new HashSet<>());
        }
        if (!vehicule.getEquipements().add(equipement)) {
            throw new ConflictException("L'équipement " + idEquipement
                    + " est déjà affecté au véhicule " + idVehicule);
        }

        vehicule = vehiculeRepository.save(vehicule);
        return vehiculeMapper.toDTO(vehicule,
                maintenanceRepository.findByVehiculeIdVehicule(idVehicule));
    }

    @Override
    @Transactional
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        if (immatriculation == null || immatriculation.isBlank()) {
            throw new IllegalArgumentException("L'immatriculation est obligatoire");
        }
        if (description != null && description.length() > 255) {
            throw new IllegalArgumentException("La description ne doit pas dépasser 255 caractères");
        }
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation.trim())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Véhicule introuvable avec l'immatriculation " + immatriculation));

        if (vehicule.getStatut() == StatutVehicule.LOUE) {
            throw new ConflictException("Le véhicule " + immatriculation
                    + " est actuellement loué : maintenance impossible");
        }

        Maintenance maintenance = new Maintenance();
        maintenance.setDescription(description);
        maintenance.setDateDebut(LocalDate.now());
        maintenance.setVehicule(vehicule);
        maintenanceRepository.save(maintenance);

        vehicule.setStatut(StatutVehicule.MAINTENANCE);
        vehicule = vehiculeRepository.save(vehicule);

        return vehiculeMapper.toDTO(vehicule,
                maintenanceRepository.findByVehiculeIdVehicule(vehicule.getIdVehicule()));
    }

    private Vehicule charger(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule", id));
    }

    private Agence chargerAgence(Long idAgence) {
        if (idAgence == null) {
            return null;
        }
        return agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", idAgence));
    }

    private Set<Equipement> chargerEquipements(Set<Long> ids) {
        Set<Equipement> equipements = new HashSet<>();
        if (ids == null) {
            return equipements;
        }
        for (Long idEquipement : ids) {
            equipements.add(equipementRepository.findById(idEquipement)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Equipement", idEquipement)));
        }
        return equipements;
    }
}
