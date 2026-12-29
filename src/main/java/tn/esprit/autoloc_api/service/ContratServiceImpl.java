
package tn.esprit.autoloc_api.service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc_api.domain.Contrat;
import tn.esprit.autoloc_api.domain.Paiement;
import tn.esprit.autoloc_api.domain.Reservation;

import tn.esprit.autoloc_api.dto.ContratDTO;
import tn.esprit.autoloc_api.dto.ContratRequestDTO;
import tn.esprit.autoloc_api.dto.ContratResponseDTO;
import tn.esprit.autoloc_api.dto.PaiementRequestDTO;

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

    // =====================================================
    // CREER UN CONTRAT AVEC SES PAIEMENTS
    // =====================================================

    @Override
    @Transactional
    public ContratResponseDTO create(ContratRequestDTO dto) {

        // 1. Récupérer la réservation
        Reservation reservation = chargerReservation(dto.reservationId());

        // 2. Vérifier que la réservation est libre
        verifierReservationLibre(reservation, null);

        // 3. Créer le contrat
        Contrat contrat = contratMapper.toEntity(dto);

        // 4. Associer la réservation au contrat
        contrat.setReservation(reservation);

        // 5. Initialiser la collection des paiements
        contrat.setPaiements(new HashSet<>());

        // 6. Créer les paiements reçus dans le DTO
        if (dto.paiements() != null) {

            for (PaiementRequestDTO paiementDTO : dto.paiements()) {

                Paiement paiement = new Paiement();

                paiement.setMontant(paiementDTO.montant());
                paiement.setDatePaiement(paiementDTO.datePaiement());
                paiement.setModePaiement(paiementDTO.modePaiement());

                // Associer le paiement au contrat
                paiement.setContrat(contrat);

                // Ajouter le paiement à la collection
                contrat.getPaiements().add(paiement);
            }
        }

        // 7. Enregistrer le contrat et ses paiements
        // grâce à CascadeType.ALL
        Contrat contratEnregistre = contratRepository.save(contrat);

        // 8. Retourner la réponse
        return contratMapper.toResponse(contratEnregistre);
    }

    // =====================================================
    // RECHERCHER LES CONTRATS PAR CLIENT
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public List<ContratResponseDTO> findByClient(String nom, String prenom) {

        return contratMapper.toResponseList(
                contratRepository
                        .findByReservationClientNomIgnoreCaseAndReservationClientPrenomIgnoreCase(
                                nom, prenom
                        )
        );
    }

    // =====================================================
    // RECHERCHER LES CONTRATS ARRIVANT A ECHEANCE
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public List<ContratResponseDTO> findContratsArrivantAEcheance(
            LocalDate debut, LocalDate fin) {

        return contratMapper.toResponseList(
                contratRepository.findContratsArrivantAEcheance(debut, fin)
        );
    }

    // =====================================================
    // RECHERCHER UN CONTRAT PAR ID
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public ContratResponseDTO findById(Long id) {

        return contratMapper.toResponse(chargerContrat(id));
    }

    // =====================================================
    // AFFICHER TOUS LES CONTRATS
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public List<ContratResponseDTO> findAll() {

        return contratMapper.toResponseList(contratRepository.findAll());
    }

    // =====================================================
    // MODIFIER UN CONTRAT
    // =====================================================

    @Override
    @Transactional
    public ContratResponseDTO update(Long id, ContratRequestDTO dto) {

        // 1. Récupérer le contrat existant
        Contrat existant = chargerContrat(id);

        // 2. Récupérer la nouvelle réservation
        Reservation reservation = chargerReservation(dto.reservationId());

        // 3. Vérifier que la réservation est libre
        verifierReservationLibre(reservation, id);

        // 4. Modifier les informations simples
        contratMapper.updateEntity(dto, existant);

        // 5. Modifier la réservation associée
        existant.setReservation(reservation);

        // 6. Enregistrer le contrat
        // Les paiements existants sont conservés
        return contratMapper.toResponse(contratRepository.save(existant));
    }

    // =====================================================
    // SUPPRIMER UN CONTRAT
    // =====================================================

    @Override
    @Transactional
    public void deleteById(Long id) {

        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contrat", id);
        }

        contratRepository.deleteById(id);
    }

    // =====================================================
    // AFFECTER UN CONTRAT A UNE RESERVATION
    // =====================================================

    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(
            LocalDate dateSignature,
            LocalDate dateDebut,
            LocalDate dateFin) {

        if (dateSignature == null || dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException(
                    "La date de signature, la date de début et la date de fin sont obligatoires"
            );
        }

        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException(
                    "La date de fin ne peut pas être antérieure à la date de début"
            );
        }

        // 1. Rechercher les réservations correspondant aux dates
        List<Reservation> candidates =
                reservationRepository.findByDateDebutAndDateFin(dateDebut, dateFin);

        if (candidates.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Aucune réservation trouvée du " + dateDebut + " au " + dateFin
            );
        }

        // 2. Garder les réservations sans contrat
        List<Reservation> sansContrat = candidates.stream()
                .filter(r -> r.getContrat() == null)
                .toList();

        if (sansContrat.isEmpty()) {
            throw new ConflictException(
                    "Toutes les réservations du " + dateDebut + " au "
                            + dateFin + " ont déjà un contrat"
            );
        }

        if (sansContrat.size() > 1) {
            throw new ConflictException(
                    sansContrat.size()
                            + " réservations sans contrat correspondent au "
                            + dateDebut + " - " + dateFin
                            + " : affectation ambiguë"
            );
        }

        // 3. Récupérer la réservation
        Reservation reservation = sansContrat.get(0);

        if (reservation.getVehicule() == null) {
            throw new ConflictException(
                    "La réservation " + reservation.getIdReservation()
                            + " n'a pas de véhicule : montant du contrat incalculable"
            );
        }

        // 4. Créer le contrat
        Contrat contrat = new Contrat();

        contrat.setDateSignature(dateSignature);

        contrat.setMontantTotal(
                CalculMontant.pour(
                        reservation.getVehicule(),
                        dateDebut,
                        dateFin
                )
        );

        contrat.setValide(true);
        contrat.setReservation(reservation);

        // 5. Enregistrer le contrat
        contrat = contratRepository.save(contrat);

        // 6. Retourner le DTO
        return contratMapper.toDTO(contrat);
    }

    // =====================================================
    // CHARGER UN CONTRAT
    // =====================================================

    private Contrat chargerContrat(Long id) {

        return contratRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Contrat", id)
                );
    }

    // =====================================================
    // CHARGER UNE RESERVATION
    // =====================================================

    private Reservation chargerReservation(Long idReservation) {

        return reservationRepository.findById(idReservation)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Réservation", idReservation)
                );
    }

    // =====================================================
    // VERIFIER SI LA RESERVATION EST LIBRE
    // =====================================================

    /**
     * Une réservation ne peut être liée qu'à un seul contrat.
     */
    private void verifierReservationLibre(
            Reservation reservation,
            Long idContratCourant) {

        Contrat lie = reservation.getContrat();

        if (lie != null &&
                (idContratCourant == null ||
                        !lie.getIdContrat().equals(idContratCourant))) {

            throw new ConflictException(
                    "La réservation " + reservation.getIdReservation()
                            + " est déjà associée au contrat "
                            + lie.getIdContrat()
            );
        }
    }
}
