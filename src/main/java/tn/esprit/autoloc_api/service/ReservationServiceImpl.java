package tn.esprit.autoloc_api.service;

import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc_api.domain.Client;
import tn.esprit.autoloc_api.domain.Contrat;
import tn.esprit.autoloc_api.domain.Reservation;
import tn.esprit.autoloc_api.domain.StatutReservation;
import tn.esprit.autoloc_api.domain.Vehicule;
import tn.esprit.autoloc_api.dto.ReservationRequestDTO;
import tn.esprit.autoloc_api.dto.ReservationResponseDTO;
import tn.esprit.autoloc_api.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc_api.exception.ConflictException;
import tn.esprit.autoloc_api.exception.ResourceNotFoundException;
import tn.esprit.autoloc_api.mapper.ReservationMapper;
import tn.esprit.autoloc_api.repository.IClientRepository;
import tn.esprit.autoloc_api.repository.IContratRepository;
import tn.esprit.autoloc_api.repository.IReservationRepository;
import tn.esprit.autoloc_api.repository.IVehiculeRepository;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IClientRepository clientRepository;
    private final IContratRepository contratRepository;
    private final ReservationMapper reservationMapper;

    @Override
    @Transactional
    public ReservationResponseDTO create(ReservationRequestDTO dto) {
        verifierDates(dto);
        Reservation reservation = reservationMapper.toEntity(dto);
        reservation.setVehicule(chargerVehicule(dto.vehiculeId()));
        reservation.setClient(chargerClient(dto.clientId()));
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponseDTO findById(Long id) {
        return reservationMapper.toResponse(charger(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findAll() {
        return reservationMapper.toResponseList(reservationRepository.findAll());
    }

    @Override
    @Transactional
    public ReservationResponseDTO update(Long id, ReservationRequestDTO dto) {
        Reservation existante = charger(id);
        verifierDates(dto);
        reservationMapper.updateEntity(dto, existante);
        existante.setVehicule(chargerVehicule(dto.vehiculeId()));
        existante.setClient(chargerClient(dto.clientId()));
        return reservationMapper.toResponse(reservationRepository.save(existante));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Réservation", id);
        }
        reservationRepository.deleteById(id);
    }

    @Override
    @Transactional
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le nom et le prénom du client sont obligatoires");
        }
        Reservation reservation = charger(idReservation);

        List<Client> clients = clientRepository
                .findByNomIgnoreCaseAndPrenomIgnoreCase(nom.trim(), prenom.trim());
        if (clients.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Client introuvable avec le nom " + nom + " et le prénom " + prenom);
        }
        if (clients.size() > 1) {
            throw new ConflictException("Plusieurs clients portent le nom " + nom
                    + " et le prénom " + prenom + " : affectation ambiguë");
        }

        reservation.setClient(clients.get(0));
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        verifierDates(requestDTO.dateDebut(), requestDTO.dateFin());

        Vehicule vehicule = chargerVehicule(requestDTO.vehiculeId());
        Client client = chargerClient(requestDTO.clientId());

        Reservation reservation = new Reservation();
        reservation.setDateDebut(requestDTO.dateDebut());
        reservation.setDateFin(requestDTO.dateFin());
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setVehicule(vehicule);
        reservation.setClient(client);
        reservation = reservationRepository.save(reservation);

        Contrat contrat = new Contrat();
        contrat.setDateSignature(requestDTO.dateSignature());
        contrat.setMontantTotal(requestDTO.montantTotal() != null
                ? requestDTO.montantTotal()
                : CalculMontant.pour(vehicule, requestDTO.dateDebut(), requestDTO.dateFin()));
        contrat.setValide(true);
        contrat.setReservation(reservation);
        contrat = contratRepository.save(contrat);

        // côté inverse du @OneToOne : nécessaire pour que contratId figure dans la réponse
        reservation.setContrat(contrat);
        return reservationMapper.toResponse(reservation);
    }

    private Reservation charger(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", id));
    }

    private Vehicule chargerVehicule(Long idVehicule) {
        return vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule", idVehicule));
    }

    private Client chargerClient(Long idClient) {
        return clientRepository.findById(idClient)
                .orElseThrow(() -> new ResourceNotFoundException("Client", idClient));
    }

    private void verifierDates(ReservationRequestDTO dto) {
        verifierDates(dto.dateDebut(), dto.dateFin());
    }

    private void verifierDates(LocalDate dateDebut, LocalDate dateFin) {
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException(
                    "La date de fin ne peut pas être antérieure à la date de début");
        }
    }
}
