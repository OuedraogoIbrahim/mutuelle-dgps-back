package com.example.gestionmutuelles.Mutuelle.Adherent.Controller;

import com.example.gestionmutuelles.Mutuelle.Adherent.DTO.AdherentCreateDTO;
import com.example.gestionmutuelles.Mutuelle.Adherent.DTO.AdherentDTO;
import com.example.gestionmutuelles.Mutuelle.Adherent.DTO.AdherentUpdateDTO;
import com.example.gestionmutuelles.Mutuelle.Adherent.Service.AdherentService;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Service.AuthenticationHelper;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Contrôleur REST pour la gestion des adhérents
 * Routes réservées aux utilisateurs liés à une mutuelle
 */
@RestController("mutuelleAdherentController")
@RequestMapping("/api/v1/mutuelles/adherents")
// @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE')")
public class AdherentController {

    private static final Logger log = LoggerFactory.getLogger(AdherentController.class);

    private final AdherentService adherentService;
    private final AuthenticationHelper authHelper;

    public AdherentController(AdherentService adherentService,
            AuthenticationHelper authHelper) {
        this.adherentService = adherentService;
        this.authHelper = authHelper;
    }

    /**
     * Créer un nouvel adhérent
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AdherentDTO> creerAdherent(
            @RequestPart("data") @Valid AdherentCreateDTO dto,
            @RequestPart("photo") MultipartFile photo) {

        try {
            UUID mutuelleId = authHelper.requireMutuelleId();

            log.info("=== Début création adhérent ===");
            log.info("DTO reçu: {}", dto);
            log.info("Photo reçue: {} - Taille: {} bytes", photo.getOriginalFilename(), photo.getSize());

            AdherentDTO adherent = adherentService.creerAdherent(dto, photo, mutuelleId);
            log.info("Adhérent créé avec succès: {}", adherent.getId());

            return ResponseEntity.status(HttpStatus.CREATED).body(adherent);

        } catch (Exception e) {
            log.error("Erreur lors de la création de l'adhérent", e);
            throw new RuntimeException("Erreur lors de la création de l'adhérent: " + e.getMessage(), e);
        }
    }

    /**
     * Lister tous les adhérents actifs (non supprimés) de la mutuelle avec filtres
     * optionnels
     */
    @GetMapping
    public ResponseEntity<Page<AdherentDTO>> listerAdherents(
            @RequestParam(required = false) String matricule,
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) String prenom,
            @RequestParam(required = false) LocalDate dateAdhesion,
            @RequestParam(required = false) UUID localiteId,
            @RequestParam(required = false) String statutCotisante,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        UUID mutuelleId = authHelper.requireMutuelleId();

        // Si aucun filtre n'est fourni, utiliser la méthode simple
        Page<AdherentDTO> adherents;
        if (matricule == null && nom == null && prenom == null && dateAdhesion == null && localiteId == null
                && statutCotisante == null) {
            adherents = adherentService.listerAdherentsActifs(mutuelleId, pageable);
        } else {
            adherents = adherentService.rechercherAdherents(mutuelleId, matricule, nom, prenom, dateAdhesion,
                    localiteId, statutCotisante, pageable);
        }

        return ResponseEntity.ok(adherents);
    }

    /**
     * Récupérer un adhérent par son ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<AdherentDTO> getAdherent(@PathVariable UUID id) {
        UUID mutuelleId = authHelper.requireMutuelleId();
        AdherentDTO adherent = adherentService.getAdherentById(id, mutuelleId);
        return ResponseEntity.ok(adherent);
    }

    /**
     * Mettre à jour un adhérent
     */
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AdherentDTO> mettreAJourAdherent(
            @PathVariable UUID id,
            @RequestPart("data") @Valid AdherentUpdateDTO dto,
            @RequestPart(value = "photo", required = false) MultipartFile photo) {
        UUID mutuelleId = authHelper.requireMutuelleId();
        AdherentDTO adherent = adherentService.mettreAJourAdherent(id, dto, photo, mutuelleId);
        return ResponseEntity.ok(adherent);
    }

    /**
     * Supprimer un adhérent (soft delete)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerAdherent(@PathVariable UUID id) {
        UUID mutuelleId = authHelper.requireMutuelleId();
        adherentService.supprimerAdherent(id, mutuelleId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Toggle le statut d'un adhérent (ACTIF <-> INACTIF)
     */
    @PatchMapping("/{id}/toggle-statut")
    public ResponseEntity<AdherentDTO> toggleStatut(@PathVariable UUID id) {
        UUID mutuelleId = authHelper.requireMutuelleId();
        AdherentDTO adherent = adherentService.toggleStatut(id, mutuelleId);
        return ResponseEntity.ok(adherent);
    }
}
