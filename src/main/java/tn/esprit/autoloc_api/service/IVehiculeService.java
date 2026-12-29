package tn.esprit.autoloc_api.service;

import java.time.LocalDate;
import java.util.List;

import tn.esprit.autoloc_api.domain.CategorieVehicule;
import tn.esprit.autoloc_api.domain.Vehicule;
import tn.esprit.autoloc_api.dto.VehiculeDTO;
import tn.esprit.autoloc_api.dto.VehiculeRequestDTO;
import tn.esprit.autoloc_api.dto.VehiculeResponseDTO;

public interface IVehiculeService {

    VehiculeResponseDTO create(VehiculeRequestDTO dto);

    VehiculeResponseDTO findById(Long id);

    List<VehiculeResponseDTO> findAll();

    VehiculeResponseDTO update(Long id, VehiculeRequestDTO dto);

    void deleteById(Long id);

    /** Ajoute l'équipement à la liste des équipements du véhicule. */
    VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);
    List<Vehicule> findVehiculesDisponibles(
            String ville,
            CategorieVehicule categorie,
            LocalDate dateDebut,
            LocalDate dateFin
    );
    /** Ouvre une maintenance (début aujourd'hui) sur le véhicule désigné par son immatriculation. */
    VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation);
}
