package com.example.gestionmutuelles.centre_sante.ActeMedical.Controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutBordereau;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Service.BordereauService;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.BordereauRequest;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.BordereauResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Contrôleur pour la gestion des bordereaux de remboursement
 */
@RestController
@RequestMapping("/api/v1/centre-sante/bordereaux")
@PreAuthorize("hasRole('AGENT_CENTRE')")
public class BordereauController {

    private final BordereauService bordereauService;

    public BordereauController(BordereauService bordereauService) {
        this.bordereauService = bordereauService;
    }

    /**
     * Récupère l'utilisateur connecté
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    /**
     * Récupère l'ID du centre de santé de l'utilisateur connecté
     */
    private UUID getCurrentCentreSanteId() {
        User user = getCurrentUser();
        if (user.getCentreSanteId() == null) {
            throw new RuntimeException("Aucun centre de santé associé à ce compte");
        }
        return user.getCentreSanteId();
    }

    /**
     * Génère un nouveau bordereau ou plusieurs bordereaux
     * 
     * Si mutuelleId est fourni : génère UN bordereau pour cette mutuelle
     * Si mutuelleId est null : génère des bordereaux pour TOUTES les mutuelles
     * ayant des actes
     * 
     * @param request Données du bordereau (mutuelleId optionnel, dates)
     * @return Bordereau créé (si mutuelleId fourni) OU liste de bordereaux créés
     *         (si mutuelleId null)
     */
    @PostMapping
    public ResponseEntity<?> genererBordereau(@Valid @RequestBody BordereauRequest request) {
        UUID centreSanteId = getCurrentCentreSanteId();
        Object response = bordereauService.genererBordereaux(request, centreSanteId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Liste les bordereaux avec filtres optionnels
     * 
     * @param mutuelleId ID de la mutuelle (optionnel)
     * @param statut     Statut du bordereau (optionnel)
     * @param dateDebut  Date de début (optionnel)
     * @param dateFin    Date de fin (optionnel)
     * @param page       Numéro de page
     * @param size       Taille de la page
     * @param sortBy     Champ de tri
     * @param sortDir    Direction du tri
     * @return Page de bordereaux (sans lignes détaillées)
     */
    @GetMapping
    public ResponseEntity<Page<BordereauResponse>> getBordereaux(
            @RequestParam(required = false) UUID mutuelleId,
            @RequestParam(required = false) StatutBordereau statut,
            @RequestParam(required = false) LocalDate dateDebut,
            @RequestParam(required = false) LocalDate dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        UUID centreSanteId = getCurrentCentreSanteId();
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<BordereauResponse> response = bordereauService.getBordereaux(
                centreSanteId, mutuelleId, statut, dateDebut, dateFin, pageable);

        return ResponseEntity.ok(response);
    }

    /**
     * Récupère un bordereau par son ID avec tous les détails
     * 
     * @param bordereauId ID du bordereau
     * @return Détails complets du bordereau avec lignes
     */
    @GetMapping("/{bordereauId}")
    public ResponseEntity<BordereauResponse> getBordereau(@PathVariable UUID bordereauId) {
        UUID centreSanteId = getCurrentCentreSanteId();
        BordereauResponse response = bordereauService.getBordereau(bordereauId, centreSanteId);
        return ResponseEntity.ok(response);
    }

    /**
     * Envoie un bordereau (passe du statut BROUILLON à ENVOYE)
     * 
     * @param bordereauId ID du bordereau
     * @return Bordereau mis à jour
     */
    @PatchMapping("/{bordereauId}/envoyer")
    public ResponseEntity<BordereauResponse> envoyerBordereau(@PathVariable UUID bordereauId) {
        UUID centreSanteId = getCurrentCentreSanteId();
        BordereauResponse response = bordereauService.envoyerBordereau(bordereauId, centreSanteId);
        return ResponseEntity.ok(response);
    }
}
