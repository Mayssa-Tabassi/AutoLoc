package tn.esprit.autoloc_api.service;

import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc_api.domain.Contrat;
import tn.esprit.autoloc_api.domain.Reservation;
import tn.esprit.autoloc_api.dto.ContratDTO;
import tn.esprit.autoloc_api.dto.ContratRequestDTO;
import tn.esprit.autoloc_api.dto.ContratResponseDTO;
import tn.esprit.autoloc_api.exception.ConflictException;
import tn.esprit.autoloc_api.exception.ResourceNotFoundException;
import tn.esprit.autoloc_api.mapper.ContratMapper;
import tn.esprit.autoloc_api.repository.IContratRepository;
import tn.esprit.autoloc_api.repository.IReservationRepository;

@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final ContratMapper contratMapper;

    @Override
    @Transactional
    public ContratResponseDTO create(ContratRequestDTO dto) {
        Reservation reservation = chargerReservation(dto.reservationId());
        verifierReservationLibre(reservation, null);

        Contrat contrat = contratMapper.toEntity(dto);
        contrat.setReservation(reservation);

        return contratMapper.toResponse(contratRepository.save(contrat));
    }

    @Override
    @Transactional(readOnly = true)
    public ContratResponseDTO findById(Long id) {
        return contratMapper.toResponse(chargerContrat(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratResponseDTO> findAll() {
        return contratMapper.toResponseList(contratRepository.findAll());
    }

    @Override
    @Transactional
    public ContratResponseDTO update(Long id, ContratRequestDTO dto) {
        Contrat existant = chargerContrat(id);

        Reservation reservation = chargerReservation(dto.reservationId());
        verifierReservationLibre(reservation, id);

        contratMapper.updateEntity(dto, existant);
        existant.setReservation(reservation);

        return contratMapper.toResponse(contratRepository.save(existant));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contrat", id);
        }

        contratRepository.deleteById(id);
    }

    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        if (dateSignature == null || dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException(
                    "La date de signature, la date de début et la date de fin sont obligatoires");
        }
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException(
                    "La date de fin ne peut pas être antérieure à la date de début");
        }

        List<Reservation> candidates = reservationRepository.findByDateDebutAndDateFin(dateDebut, dateFin);
        if (candidates.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Aucune réservation trouvée du " + dateDebut + " au " + dateFin);
        }
        List<Reservation> sansContrat = candidates.stream()
                .filter(r -> r.getContrat() == null)
                .toList();
        if (sansContrat.isEmpty()) {
            throw new ConflictException("Toutes les réservations du " + dateDebut + " au "
                    + dateFin + " ont déjà un contrat");
        }
        if (sansContrat.size() > 1) {
            throw new ConflictException(sansContrat.size() + " réservations sans contrat correspondent au "
                    + dateDebut + " - " + dateFin + " : affectation ambiguë");
        }

        Reservation reservation = sansContrat.get(0);
        if (reservation.getVehicule() == null) {
            throw new ConflictException("La réservation " + reservation.getIdReservation()
                    + " n'a pas de véhicule : montant du contrat incalculable");
        }

        Contrat contrat = new Contrat();
        contrat.setDateSignature(dateSignature);
        contrat.setMontantTotal(CalculMontant.pour(reservation.getVehicule(), dateDebut, dateFin));
        contrat.setValide(true);
        contrat.setReservation(reservation);
        contrat = contratRepository.save(contrat);

        reservation.setContrat(contrat);
        return contratMapper.toDTO(contrat);
    }

    private Contrat chargerContrat(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }

    private Reservation chargerReservation(Long idReservation) {
        return reservationRepository.findById(idReservation)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Réservation", idReservation));
    }

    /** Une réservation ne peut être liée qu'à un seul contrat (OneToOne). */
    private void verifierReservationLibre(Reservation reservation, Long idContratCourant) {
        Contrat lie = reservation.getContrat();
        if (lie != null && !lie.getIdContrat().equals(idContratCourant)) {
            throw new ConflictException(
                    "La réservation " + reservation.getIdReservation()
                            + " est déjà associée au contrat " + lie.getIdContrat());
        }
    }
}
