package tn.esprit.autoloc_api.repository;

import tn.esprit.autoloc_api.domain.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IPaiementRepository
        extends JpaRepository<Paiement, Long> {
}