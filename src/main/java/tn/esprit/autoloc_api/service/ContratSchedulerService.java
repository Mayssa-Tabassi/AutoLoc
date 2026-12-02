package tn.esprit.autoloc_api.service;

import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc_api.domain.Contrat;
import tn.esprit.autoloc_api.dto.ContratResponseDTO;
import tn.esprit.autoloc_api.mapper.ContratMapper;
import tn.esprit.autoloc_api.repository.IContratRepository;

/**
 * Tâche planifiée : identifie les contrats arrivant à échéance sous 48 heures.
 * L'échéance d'un contrat est la date de fin de sa réservation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ContratSchedulerService {

    private static final int HORIZON_JOURS = 2; // 48 heures

    private final IContratRepository contratRepository;
    private final ContratMapper contratMapper;

    /** Du lundi au vendredi à 07h00. (Pour tous les jours : "0 0 7 * * *"). */
    @Scheduled(cron = "0 0 7 * * MON-FRI")
    public void signalerContratsArrivantAEcheance() {
        List<ContratResponseDTO> contrats = identifierContratsArrivantAEcheance();

        if (contrats.isEmpty()) {
            log.info("Aucun contrat n'arrive à échéance dans les 48 prochaines heures");
            return;
        }
        log.warn("{} contrat(s) arrivent à échéance dans les 48 prochaines heures :", contrats.size());
        contrats.forEach(c -> log.warn(" - contrat {} (réservation {})", c.idContrat(), c.reservationId()));
    }

    /** Contrats valides dont la réservation se termine entre aujourd'hui et dans 48 h. */
    @Transactional(readOnly = true)
    public List<ContratResponseDTO> identifierContratsArrivantAEcheance() {
        LocalDate aujourdhui = LocalDate.now();
        List<Contrat> contrats = contratRepository
                .findContratsArrivantAEcheance(aujourdhui, aujourdhui.plusDays(HORIZON_JOURS));
        return contratMapper.toResponseList(contrats);
    }
}
