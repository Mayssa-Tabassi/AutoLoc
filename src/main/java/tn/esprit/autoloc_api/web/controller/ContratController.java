
package tn.esprit.autoloc_api.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc_api.dto.ContratDTO;
import tn.esprit.autoloc_api.dto.ContratRequestDTO;
import tn.esprit.autoloc_api.dto.ContratResponseDTO;
import tn.esprit.autoloc_api.service.IContratService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final IContratService contratService;

    // 1. GET : afficher tous les contrats
    @GetMapping
    public List<ContratResponseDTO> findAll() {
        return contratService.findAll();
    }

    // 2. GET : afficher un contrat par son ID
    @GetMapping("/{id}")
    public ContratResponseDTO findById(@PathVariable Long id) {
        return contratService.findById(id);
    }

    // 3. POST : créer un contrat
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratResponseDTO create(
            @Valid @RequestBody ContratRequestDTO contrat) {
        return contratService.create(contrat);
    }

    // 4. PUT : modifier un contrat
    @PutMapping("/{id}")
    public ContratResponseDTO update(
            @PathVariable Long id,
            @Valid @RequestBody ContratRequestDTO contrat) {
        return contratService.update(id, contrat);
    }

    // 5. DELETE : supprimer un contrat
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        contratService.deleteById(id);
    }

    // 6. GET : rechercher les contrats par nom et prénom du client
    @GetMapping("/client")
    public List<ContratResponseDTO> findByClient(
            @RequestParam String nom,
            @RequestParam String prenom) {
        return contratService.findByClient(nom, prenom);
    }

    // 7. GET : rechercher les contrats arrivant à échéance
    @GetMapping("/echeance")
    public List<ContratResponseDTO> findContratsArrivantAEcheance(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate debut,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fin) {

        return contratService.findContratsArrivantAEcheance(debut, fin);
    }

    // 8. POST : affecter un contrat à une réservation
    @PostMapping("/affecter-reservation")
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDTO affecterContratAReservation(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateSignature,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateDebut,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateFin) {

        return contratService.affecterContratAReservation(
                dateSignature, dateDebut, dateFin
        );
    }
}
