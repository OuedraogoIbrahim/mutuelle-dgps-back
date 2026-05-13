package com.example.gestionmutuelles.Mutuelle.ActeMedical.Controller;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.service.BordereauInterMutuelleService;
import com.example.gestionmutuelles.Enum.StatutBordereauInterMutualite;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.*;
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
 * Contrôleur pour la gestion des bordereaux inter-mutuelles côté mutuelle
 * prestataire
 */
@RestController
@RequestMapping("/api/v1/mutuelle/actes-medicaux-inter/bordereaux")
@PreAuthorize("hasRole('GESTIONNAIRE_MUTUELLE')")
public class BordereauInterMutuelleController {

    private final BordereauInterMutuelleService bordereauService;

    public BordereauInterMutuelleController(BordereauInterMutuelleService bordereauService) {
        this.bordereauService = bordereauService;
    }

    /**
     * Génère un nouveau bordereau inter-mutuelle
     * La mutuelle connectée est la mutuelle PRESTATAIRE (créancière)
     * Récupère les actes EN_ATTENTE pour la période donnée
     *
     * @param request Dates de début et fin de la période
     * @return Bordereau créé avec statut BROUILLON
     */
    @PostMapping
    public ResponseEntity<BordereauInterMutuelleResponse> genererBordereau(
            @Valid @RequestBody BordereauInterMutuelleRequest request) {
        BordereauInterMutuelleResponse response = bordereauService.genererBordereau(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Liste les bordereaux inter-mutuelles créés (PRESTATAIRE)
     * Affiche les bordereaux créés par la mutuelle connectée (en tant que
     * prestataire/créancière)
     *
     * @param statut            Filtre par statut (optionnel)
     * @param mutuelleDébitrice Filtre par mutuelle bénéficiaire (optionnel)
     * @param dateDebut         Filtre par date de création >= dateDebut (optionnel)
     * @param dateFin           Filtre par date de création <= dateFin (optionnel)
     * @param page              Numéro de page (0-based)
     * @param size              Taille de la page
     * @param sortBy            Champ de tri (par défaut: dateCreation)
     * @param sortDir           Direction du tri (asc ou desc, par défaut: desc)
     * @return Page de bordereaux en tant que prestataire
     */
    @GetMapping("/prestataire")
    public ResponseEntity<Page<BordereauInterMutuelleResponse>> getBordereauPrestataire(
            @RequestParam(required = false) StatutBordereauInterMutualite statut,
            @RequestParam(required = false) UUID mutuelleDébitrice,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "dateCreation") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<BordereauInterMutuelleResponse> bordereaux = bordereauService.getBordereauPrestataire(
                statut,
                mutuelleDébitrice,
                dateDebut,
                dateFin,
                pageable);

        return ResponseEntity.ok(bordereaux);
    }

    /**
     * Liste les bordereaux inter-mutuelles reçus (BENEFICIAIRE)
     * Affiche les bordereaux reçus par la mutuelle connectée (en tant que
     * bénéficiaire/débitrice)
     *
     * @param statut             Filtre par statut (optionnel)
     * @param mutuelleCreanciere Filtre par mutuelle prestataire (optionnel)
     * @param dateDebut          Filtre par date de création >= dateDebut
     *                           (optionnel)
     * @param dateFin            Filtre par date de création <= dateFin (optionnel)
     * @param page               Numéro de page (0-based)
     * @param size               Taille de la page
     * @param sortBy             Champ de tri (par défaut: dateCreation)
     * @param sortDir            Direction du tri (asc ou desc, par défaut: desc)
     * @return Page de bordereaux en tant que bénéficiaire
     */
    @GetMapping("/beneficiaire")
    public ResponseEntity<Page<BordereauInterMutuelleResponse>> getBordereauBeneficiaire(
            @RequestParam(required = false) StatutBordereauInterMutualite statut,
            @RequestParam(required = false) UUID mutuelleCreanciere,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "dateCreation") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<BordereauInterMutuelleResponse> bordereaux = bordereauService.getBordereauBeneficiaire(
                statut,
                mutuelleCreanciere,
                dateDebut,
                dateFin,
                pageable);

        return ResponseEntity.ok(bordereaux);
    }

    /**
     * Liste les bordereaux inter-mutuelles avec filtres optionnels
     * Affiche les bordereaux créés par la mutuelle connectée (en tant que
     * prestataire)
     * 
     * @deprecated Utiliser /prestataire ou /beneficiaire à la place
     *
     * @param statut            Filtre par statut (optionnel)
     * @param mutuelleDébitrice Filtre par mutuelle bénéficiaire (optionnel)
     * @param dateDebut         Filtre par date de création >= dateDebut (optionnel)
     * @param dateFin           Filtre par date de création <= dateFin (optionnel)
     * @param page              Numéro de page (0-based)
     * @param size              Taille de la page
     * @param sortBy            Champ de tri (par défaut: dateCreation)
     * @param sortDir           Direction du tri (asc ou desc, par défaut: desc)
     * @return Page de bordereaux
     */
    @GetMapping
    @Deprecated
    public ResponseEntity<Page<BordereauInterMutuelleResponse>> getBordereaux(
            @RequestParam(required = false) StatutBordereauInterMutualite statut,
            @RequestParam(required = false) UUID mutuelleDébitrice,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "dateCreation") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<BordereauInterMutuelleResponse> bordereaux = bordereauService.getBordereaux(
                statut,
                mutuelleDébitrice,
                dateDebut,
                dateFin,
                pageable);

        return ResponseEntity.ok(bordereaux);
    }

    /**
     * Récupère le détail d'un bordereau inter-mutuelle
     *
     * @param bordereauId ID du bordereau
     * @return Détail du bordereau
     */
    @GetMapping("/{bordereauId}")
    public ResponseEntity<BordereauInterMutuelleResponse> getBordereau(@PathVariable UUID bordereauId) {
        BordereauInterMutuelleResponse bordereau = bordereauService.getBordereau(bordereauId);
        return ResponseEntity.ok(bordereau);
    }

    /**
     * Soumet un bordereau (passe du statut BROUILLON à SOUMIS)
     * Seulement le prestataire peut soumettre
     *
     * @param bordereauId ID du bordereau
     * @return Bordereau mis à jour
     */
    @PatchMapping("/{bordereauId}/soumettre")
    public ResponseEntity<BordereauInterMutuelleResponse> soumettreBordereau(@PathVariable UUID bordereauId) {
        BordereauInterMutuelleResponse response = bordereauService.soumettreBordereau(bordereauId);
        return ResponseEntity.ok(response);
    }

    /**
     * Approuve un bordereau (SOUMIS/ENVOYE -> VALIDE)
     * Seulement la mutuelle bénéficiaire peut approuver
     *
     * @param bordereauId ID du bordereau
     * @return Bordereau mis à jour
     */
    @PatchMapping("/{bordereauId}/approuver")
    public ResponseEntity<BordereauInterMutuelleResponse> approuverBordereau(@PathVariable UUID bordereauId) {
        BordereauInterMutuelleResponse bordereau = bordereauService.approuverBordereau(bordereauId);
        return ResponseEntity.ok(bordereau);
    }

    /**
     * Rejette un bordereau (SOUMIS/ENVOYE -> REJETE)
     * Seulement la mutuelle bénéficiaire peut rejeter
     *
     * @param bordereauId ID du bordereau
     * @param request     Motif du rejet
     * @return Bordereau mis à jour
     */
    @PatchMapping("/{bordereauId}/rejeter")
    public ResponseEntity<BordereauInterMutuelleResponse> rejeterBordereau(
            @PathVariable UUID bordereauId,
            @Valid @RequestBody RejetBordereauInterMutuelleRequest request) {
        BordereauInterMutuelleResponse bordereau = bordereauService.rejeterBordereau(bordereauId, request);
        return ResponseEntity.ok(bordereau);
    }

    /**
     * Enregistre un paiement sur un bordereau inter-mutuelle
     * Seulement la mutuelle bénéficiaire (débitrice) peut payer
     * Met à jour automatiquement le statut (VALIDE -> PARTIELLEMENT_PAYE ou
     * REMBOURSE)
     *
     * @param bordereauId ID du bordereau
     * @param request     Montant et détails du paiement
     * @return Bordereau mis à jour
     */
    @PostMapping("/{bordereauId}/paiements")
    public ResponseEntity<BordereauInterMutuelleResponse> enregistrerPaiement(
            @PathVariable UUID bordereauId,
            @Valid @RequestBody PaiementBordereauInterMutuelleRequest request) {
        BordereauInterMutuelleResponse bordereau = bordereauService.enregistrerPaiement(bordereauId, request);
        return ResponseEntity.ok(bordereau);
    }

    /**
     * Récupère l'historique des paiements d'un bordereau
     *
     * @param bordereauId ID du bordereau
     * @return Liste des paiements effectués
     */
    @GetMapping("/{bordereauId}/paiements")
    public ResponseEntity<List<PaiementBordereauInterMutuelleResponse>> getPaiements(@PathVariable UUID bordereauId) {
        List<PaiementBordereauInterMutuelleResponse> paiements = bordereauService.getPaiements(bordereauId);
        return ResponseEntity.ok(paiements);
    }
}
