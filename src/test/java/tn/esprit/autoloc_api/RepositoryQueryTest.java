package tn.esprit.autoloc_api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tn.esprit.autoloc_api.repository.IAgenceRepository;
import tn.esprit.autoloc_api.repository.IVehiculeRepository;

import java.math.BigDecimal;

@SpringBootTest
class RepositoryQueryTest {

    @Autowired
    private IAgenceRepository agenceRepository;

    @Autowired
    private IVehiculeRepository vehiculeRepository;

    @Test
    void testerKeyword() {
        var agences =
                agenceRepository
                        .findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(
                                new BigDecimal("500")
                        );

        agences.forEach(System.out::println);
    }

    @Test
    void testerJPQL() {
        var resultats =
                agenceRepository.chiffreAffairesParAgence();

        resultats.forEach(System.out::println);
    }
}