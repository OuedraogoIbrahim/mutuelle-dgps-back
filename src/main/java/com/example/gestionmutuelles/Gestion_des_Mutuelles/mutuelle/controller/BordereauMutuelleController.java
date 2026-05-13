package com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.controller;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.service.BordereauMutuelleService;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutBordereau;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.BordereauMutuelleRequest;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.BordereauResponse;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.PaiementBordereauRequest;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.PaiementBordereauResponse;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.RejetBordereauRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Contrôleur pour la gestion des bordereaux côté mutuelle
 */
@RestController
@RequestMapping("/api/v1/mutuelles/bordereaux")
@PreAuthorize("hasRole('GESTIONNAIRE_MUTUELLE')")
public class BordereauMutuelleController {

    private final BordereauMutuelleService bordereauMutuelleService;

    public BordereauMutuelleController(BordereauMutuelleService bordereauMutuelleService) {
        this.bordereauMutuelleService = bordereauMutuelleService;
    }

    /**
     * Génère un ou plusieurs bordereaux
     * Si centreSanteId fourni dans le body : génère pour ce centre uniquement
     * Si centreSanteId null : génère pour tous les centres de santé avec actes
     * 
     * @param request Données du bordereau (centreSanteId optionnel, dates
     *                obligatoires)
     * @return BordereauResponse (unique) ou BordereauMultipleResponseMutuelle
     *         (multiple)
     */
    @PostMapping
    public ResponseEntity<?> genererBordereaux(@Valid @RequestBody BordereauMutuelleRequest request) {
        Object response = bordereauMutuelleService.genererBordereaux(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Génère un nouveau bordereau pour un centre de santé spécifique (endpoint
     * legacy)
     * 
     * @param centreSanteId ID du centre de santé pour lequel générer le bordereau
     * @param request       Données du bordereau (dates)
     * @return Bordereau créé avec statut ENVOYE
     * @deprecated Utiliser POST /bordereaux avec centreSanteId dans le body
     */
    @Deprecated
    @PostMapping("/centre-sante/{centreSanteId}")
    public ResponseEntity<BordereauResponse> genererBordereau(
            @PathVariable UUID centreSanteId,
            @Valid @RequestBody BordereauMutuelleRequest request) {
        BordereauResponse response = bordereauMutuelleService.genererBordereauUnique(request, centreSanteId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Liste les bordereaux avec filtres optionnels
     */
    @GetMapping
    public ResponseEntity<Page<BordereauResponse>> getBordereaux(
            @RequestParam(required = false) UUID centreSanteId,
            @RequestParam(required = false) StatutBordereau statut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<BordereauResponse> bordereaux = bordereauMutuelleService.getBordereaux(
                centreSanteId,
                statut,
                dateDebut,
                dateFin,
                pageable);

        return ResponseEntity.ok(bordereaux);
    }

    /**
     * Récupère le détail d'un bordereau
     */
    @GetMapping("/{bordereauId}")
    public ResponseEntity<BordereauResponse> getBordereau(@PathVariable UUID bordereauId) {
        BordereauResponse bordereau = bordereauMutuelleService.getBordereau(bordereauId);
        return ResponseEntity.ok(bordereau);
    }

    /**
     * Soumet un bordereau (passe du statut BROUILLON à SOUMIS)
     * 
     * @param bordereauId ID du bordereau
     * @return Bordereau mis à jour
     */
    @PatchMapping("/{bordereauId}/soumettre")
    public ResponseEntity<BordereauResponse> soumettreBordereau(@PathVariable UUID bordereauId) {
        BordereauResponse response = bordereauMutuelleService.soumettreBordereau(bordereauId);
        return ResponseEntity.ok(response);
    }

    /**
     * Approuve un bordereau (ENVOYE -> VALIDE)
     */
    @PatchMapping("/{bordereauId}/approuver")
    public ResponseEntity<BordereauResponse> approuverBordereau(@PathVariable UUID bordereauId) {
        BordereauResponse bordereau = bordereauMutuelleService.approuverBordereau(bordereauId);
        return ResponseEntity.ok(bordereau);
    }

    /**
     * Rejette un bordereau (ENVOYE -> REJETE)
     */
    @PatchMapping("/{bordereauId}/rejeter")
    public ResponseEntity<BordereauResponse> rejeterBordereau(
            @PathVariable UUID bordereauId,
            @Valid @RequestBody RejetBordereauRequest request) {
        BordereauResponse bordereau = bordereauMutuelleService.rejeterBordereau(bordereauId, request);
        return ResponseEntity.ok(bordereau);
    }

    /**
     * Enregistre un paiement sur un bordereau
     */
    @PostMapping("/{bordereauId}/paiements")
    public ResponseEntity<BordereauResponse> enregistrerPaiement(
            @PathVariable UUID bordereauId,
            @Valid @RequestBody PaiementBordereauRequest request) {
        BordereauResponse bordereau = bordereauMutuelleService.enregistrerPaiement(bordereauId, request);
        return ResponseEntity.ok(bordereau);
    }

    /**
     * Récupère l'historique des paiements d'un bordereau
     */
    @GetMapping("/{bordereauId}/paiements")
    public ResponseEntity<List<PaiementBordereauResponse>> getPaiements(@PathVariable UUID bordereauId) {
        List<PaiementBordereauResponse> paiements = bordereauMutuelleService.getPaiements(bordereauId);
        return ResponseEntity.ok(paiements);
    }
}
