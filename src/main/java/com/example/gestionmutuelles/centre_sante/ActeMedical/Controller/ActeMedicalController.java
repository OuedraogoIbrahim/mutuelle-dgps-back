package com.example.gestionmutuelles.centre_sante.ActeMedical.Controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Service.ActeMedicalService;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.*;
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

import java.util.UUID;

/**
 * Contrôleur pour la gestion des actes médicaux des centres de santé
 */
@RestController
@RequestMapping("/api/v1/centre-sante/actes-medicaux")
@PreAuthorize("hasRole('AGENT_CENTRE')")
public class ActeMedicalController {

    private final ActeMedicalService acteMedicalService;

    public ActeMedicalController(ActeMedicalService acteMedicalService) {
        this.acteMedicalService = acteMedicalService;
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
     * Vérifie l'éligibilité d'un bénéficiaire pour les soins
     * 
     * @param request Demande de vérification d'éligibilité
     * @return Réponse d'éligibilité avec les informations du bénéficiaire, mutuelle
     *         et convention
     */
    @PostMapping("/verifier-eligibilite")
    public ResponseEntity<EligibiliteResponse> verifierEligibilite(
            @Valid @RequestBody EligibiliteRequest request) {
        UUID centreSanteId = getCurrentCentreSanteId();
        EligibiliteResponse response = acteMedicalService.verifierEligibilite(request, centreSanteId);
        return ResponseEntity.ok(response);
    }

    /**
     * Récupère la convention active pour un bénéficiaire
     * 
     * @param beneficiaireId ID du bénéficiaire
     * @return Convention active avec les informations essentielles
     */
    @GetMapping("/convention/{beneficiaireId}")
    public ResponseEntity<ConventionActiveResponse> getConventionActive(
            @PathVariable UUID beneficiaireId) {
        UUID centreSanteId = getCurrentCentreSanteId();
        ConventionActiveResponse response = acteMedicalService.getConventionActive(beneficiaireId, centreSanteId);
        return ResponseEntity.ok(response);
    }

    /**
     * Enregistre un nouvel acte médical
     * 
     * @param request Demande de création d'acte médical avec les lignes de soins
     * @return Acte médical créé avec les montants calculés
     */
    @PostMapping
    public ResponseEntity<ActeMedicalResponse> creerActeMedical(
            @Valid @RequestBody ActeMedicalRequest request) {
        UUID centreSanteId = getCurrentCentreSanteId();
        ActeMedicalResponse response;

        if (request.payeParBeneficiaire() != null && request.payeParBeneficiaire()) {
            response = acteMedicalService.creerActeMedicalPayeeParBeneficiaire(request, centreSanteId);
        } else {
            response = acteMedicalService.creerActeMedical(request, centreSanteId);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Liste tous les actes médicaux du centre de santé avec filtres optionnels
     * 
     * @param mutuelleId ID de la mutuelle (optionnel)
     * @param statut     Statut de l'acte (optionnel)
     * @param dateDebut  Date de début (optionnel)
     * @param dateFin    Date de fin (optionnel)
     * @param page       Numéro de page (0-based)
     * @param size       Taille de la page
     * @param sortBy     Champ de tri (par défaut: dateActe)
     * @param sortDir    Direction du tri (asc ou desc, par défaut: desc)
     * @return Page d'actes médicaux
     */
    @GetMapping
    public ResponseEntity<Page<ActeMedicalResponse>> getActesMedicaux(
            @RequestParam(required = false) UUID mutuelleId,
            @RequestParam(required = false) com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutActeMedical statut,
            @RequestParam(required = false) java.time.LocalDate dateDebut,
            @RequestParam(required = false) java.time.LocalDate dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "dateActe") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        UUID centreSanteId = getCurrentCentreSanteId();
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<ActeMedicalResponse> response = acteMedicalService.getActesMedicaux(
                centreSanteId, mutuelleId, statut, dateDebut, dateFin, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Récupère la liste des mutuelles ayant une convention active avec le centre de
     * santé
     * 
     * @param page Numéro de page (0-based)
     * @param size Taille de la page
     * @return Page de mutuelles avec conventions actives
     */
    @GetMapping("/mutuelles")
    public ResponseEntity<Page<MutuelleConventionResponse>> getMutuellesAvecConventions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {
        UUID centreSanteId = getCurrentCentreSanteId();
        Pageable pageable = PageRequest.of(page, size, Sort.by("mutuelle.nom").ascending());
        Page<MutuelleConventionResponse> response = acteMedicalService.getMutuellesAvecConventions(centreSanteId,
                pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Récupère un acte médical par son ID
     * 
     * @param acteMedicalId ID de l'acte médical
     * @return Détails complets de l'acte médical
     */
    @GetMapping("/{acteMedicalId}")
    public ResponseEntity<ActeMedicalResponse> getActeMedical(@PathVariable UUID acteMedicalId) {
        ActeMedicalResponse response = acteMedicalService.getActeMedical(acteMedicalId);
        return ResponseEntity.ok(response);
    }

    // ================== ACTES MÉDICAUX PAYÉS PAR BÉNÉFICIAIRES ==================

    /**
     * Liste tous les actes médicaux payés par bénéficiaires du centre de santé avec
     * filtres optionnels
     * 
     * @param mutuelleId ID de la mutuelle (optionnel)
     * @param dateDebut  Date de début (optionnel)
     * @param dateFin    Date de fin (optionnel)
     * @param page       Numéro de page (0-based)
     * @param size       Taille de la page
     * @param sortBy     Champ de tri (par défaut: dateActe)
     * @param sortDir    Direction du tri (asc ou desc, par défaut: desc)
     * @return Réponse contenant le montant total perçu et la page d'actes
     */
    @GetMapping("/payees-par-beneficiaires")
    public ResponseEntity<ActeMedicalPayeeParBeneficiaireResponse> getActesPayeesParBeneficiaires(
            @RequestParam(required = false) UUID mutuelleId,
            @RequestParam(required = false) java.time.LocalDate dateDebut,
            @RequestParam(required = false) java.time.LocalDate dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "dateActe") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        UUID centreSanteId = getCurrentCentreSanteId();
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        ActeMedicalPayeeParBeneficiaireResponse response = acteMedicalService.getActesPayeesParBeneficiaires(
                centreSanteId, mutuelleId, dateDebut, dateFin, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Récupère les détails d'un acte médical payé par bénéficiaire
     * 
     * @param acteMedicalId ID de l'acte médical
     * @return Détails complets de l'acte médical payé par bénéficiaire
     */
    @GetMapping("/payees-par-beneficiaires/{acteMedicalId}")
    public ResponseEntity<ActeMedicalResponse> getActePayeeParBeneficiaire(@PathVariable UUID acteMedicalId) {
        UUID centreSanteId = getCurrentCentreSanteId();
        ActeMedicalResponse response = acteMedicalService.getActePayeeParBeneficiaire(acteMedicalId, centreSanteId);
        return ResponseEntity.ok(response);
    }
}
