package com.example.gestionmutuelles.Mutuelle.PersonneACharge.Controller;

import com.example.gestionmutuelles.Mutuelle.PersonneACharge.DTO.PersonneAChargeCreateDTO;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.DTO.PersonneAChargeDTO;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.DTO.PersonneAChargeUpdateDTO;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.Service.PersonneAChargeService;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Service.AuthenticationHelper;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * Contrôleur REST pour la gestion des personnes à charge
 * Routes réservées aux utilisateurs liés à une mutuelle
 */
@RestController("mutuellePersonneAChargeController")
@RequestMapping("/api/v1/mutuelles/personnes-a-charge")
public class PersonneAChargeController {

    private final PersonneAChargeService personneAChargeService;
    private final AuthenticationHelper authHelper;

    public PersonneAChargeController(PersonneAChargeService personneAChargeService,
            AuthenticationHelper authHelper) {
        this.personneAChargeService = personneAChargeService;
        this.authHelper = authHelper;
    }

    /**
     * Créer une personne à charge avec photo
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PersonneAChargeDTO> creerPersonneACharge(
            @Valid @RequestPart("data") PersonneAChargeCreateDTO dto,
            @RequestPart("photo") MultipartFile photo) {
        UUID mutuelleId = authHelper.requireMutuelleId();
        PersonneAChargeDTO personne = personneAChargeService.creerPersonneACharge(dto, photo, mutuelleId);
        return ResponseEntity.status(HttpStatus.CREATED).body(personne);
    }

    /**
     * Lister toutes les personnes à charge de la mutuelle (actives uniquement)
     * Filtres optionnels : adherentId, statut, nom, prenom
     */
    @GetMapping
    public ResponseEntity<Page<PersonneAChargeDTO>> listerPersonnesACharge(
            @RequestParam(required = false) UUID adherentId,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) String prenom,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        UUID mutuelleId = authHelper.requireMutuelleId();
        Page<PersonneAChargeDTO> personnes = personneAChargeService.listerPersonnesACharge(
                mutuelleId, adherentId, statut, nom, prenom, pageable);
        return ResponseEntity.ok(personnes);
    }

    /**
     * Récupérer une personne à charge par son ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<PersonneAChargeDTO> getPersonneACharge(@PathVariable UUID id) {
        UUID mutuelleId = authHelper.requireMutuelleId();
        PersonneAChargeDTO personne = personneAChargeService.getPersonneAChargeById(id, mutuelleId);
        return ResponseEntity.ok(personne);
    }

    /**
     * Mettre à jour une personne à charge avec photo optionnelle
     */
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PersonneAChargeDTO> mettreAJourPersonneACharge(
            @PathVariable UUID id,
            @Valid @RequestPart("data") PersonneAChargeUpdateDTO dto,
            @RequestPart(value = "photo", required = false) MultipartFile photo) {
        UUID mutuelleId = authHelper.requireMutuelleId();
        PersonneAChargeDTO personne = personneAChargeService.mettreAJourPersonneACharge(id, dto, photo, mutuelleId);
        return ResponseEntity.ok(personne);
    }

    /**
     * Supprimer une personne à charge (soft delete)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerPersonneACharge(@PathVariable UUID id) {
        UUID mutuelleId = authHelper.requireMutuelleId();
        personneAChargeService.supprimerPersonneACharge(id, mutuelleId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Toggle le statut d'une personne à charge (ACTIF <-> INACTIF)
     */
    @PatchMapping("/{id}/toggle-statut")
    public ResponseEntity<PersonneAChargeDTO> toggleStatut(@PathVariable UUID id) {
        UUID mutuelleId = authHelper.requireMutuelleId();
        PersonneAChargeDTO personne = personneAChargeService.toggleStatut(id, mutuelleId);
        return ResponseEntity.ok(personne);
    }
}
