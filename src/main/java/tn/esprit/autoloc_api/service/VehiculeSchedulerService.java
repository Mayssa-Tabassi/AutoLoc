package tn.esprit.autoloc_api.service;

import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc_api.domain.Reservation;
import tn.esprit.autoloc_api.domain.StatutReservation;
import tn.esprit.autoloc_api.domain.StatutVehicule;
import tn.esprit.autoloc_api.domain.Vehicule;
import tn.esprit.autoloc_api.repository.IReservationRepository;
import tn.esprit.autoloc_api.repository.IVehiculeRepository;

/**
 * Tâche planifiée : à la fin d'une location, la réservation passe à TERMINEE
 * et le véhicule redevient DISPONIBLE.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    /** Tous les jours à 01h00. */
    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void libererVehiculesDesLocationsTerminees() {
        LocalDate aujourdhui = LocalDate.now();

        // À 01h00, toute location dont la date de fin est antérieure à aujourd'hui est terminée.
        List<Reservation> terminees = reservationRepository
                .findByStatutAndDateFinBefore(StatutReservation.CONFIRMEE, aujourdhui);

        for (Reservation reservation : terminees) {
            reservation.setStatut(StatutReservation.TERMINEE);
            reservationRepository.save(reservation);

            Vehicule vehicule = reservation.getVehicule();
            if (vehicule != null
                    && vehicule.getStatut() == StatutVehicule.LOUE
                    && !encoreLoue(vehicule, aujourdhui)) {
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
                vehiculeRepository.save(vehicule);
            }
        }
        log.info("{} location(s) clôturée(s) (statut TERMINEE)", terminees.size());
    }

    /** Une autre location confirmée couvre-t-elle encore le véhicule aujourd'hui ? */
    private boolean encoreLoue(Vehicule vehicule, LocalDate date) {
        return reservationRepository
                .existsByVehiculeIdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                        vehicule.getIdVehicule(), StatutReservation.CONFIRMEE, date, date);
    }
}
