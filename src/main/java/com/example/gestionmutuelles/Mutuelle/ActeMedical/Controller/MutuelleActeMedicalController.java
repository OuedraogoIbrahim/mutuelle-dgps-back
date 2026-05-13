package com.example.gestionmutuelles.Mutuelle.ActeMedical.Controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Mutuelle.ActeMedical.Service.MutuelleActeMedicalService;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutActeMedical;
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

import java.time.LocalDate;
import java.util.UUID;

/**
 * Contrôleur pour la gestion des actes médicaux par les mutuelles
 * Permet aux mutuelles de saisir les actes médicaux à la place des centres de
 * santé
 */
@RestController
@RequestMapping("/api/v1/mutuelle/actes-medicaux")
@PreAuthorize("hasRole('GESTIONNAIRE_MUTUELLE')")
public class MutuelleActeMedicalController {

    private final MutuelleActeMedicalService acteMedicalService;

    public MutuelleActeMedicalController(MutuelleActeMedicalService acteMedicalService) {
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
     * Récupère l'ID de la mutuelle de l'utilisateur connecté
     */
    private UUID getCurrentMutuelleId() {
        User user = getCurrentUser();
        if (user.getMutuelleId() == null) {
            throw new RuntimeException("Aucune mutuelle associée à ce compte");
        }
        return user.getMutuelleId();
    }

    /**
     * Vérifie l'éligibilité d'un bénéficiaire pour les soins dans un centre de
     * santé
     * 
     * @param centreSanteId ID du centre de santé
     * @param request       Demande de vérification d'éligibilité
     * @return Réponse d'éligibilité avec les informations du bénéficiaire, mutuelle
     *         et convention
     */
    @PostMapping("/centre-sante/{centreSanteId}/verifier-eligibilite")
    public ResponseEntity<EligibiliteResponse> verifierEligibilite(
            @PathVariable UUID centreSanteId,
            @Valid @RequestBody EligibiliteRequest request) {
        EligibiliteResponse response = acteMedicalService.verifierEligibilite(request, centreSanteId);
        return ResponseEntity.ok(response);
    }

    /**
     * Récupère la convention active pour un bénéficiaire dans un centre de santé
     * 
     * @param centreSanteId  ID du centre de santé
     * @param beneficiaireId ID du bénéficiaire
     * @return Convention active avec les informations essentielles
     */
    @GetMapping("/centre-sante/{centreSanteId}/convention/{beneficiaireId}")
    public ResponseEntity<ConventionActiveResponse> getConventionActive(
            @PathVariable UUID centreSanteId,
            @PathVariable UUID beneficiaireId) {
        ConventionActiveResponse response = acteMedicalService.getConventionActive(beneficiaireId, centreSanteId);
        return ResponseEntity.ok(response);
    }

    /**
     * Enregistre un nouvel acte médical pour un centre de santé
     * Peut créer soit un acte remboursable par la mutuelle, soit un acte payé
     * entièrement par le bénéficiaire
     * 
     * @param centreSanteId ID du centre de santé pour lequel l'acte est créé
     * @param request       Demande de création d'acte médical avec les lignes de
     *                      soins
     *                      - payeParBeneficiaire (optionnel): true pour créer dans
     *                      ActeMedicalPayeeParBeneficiaire
     * @return Acte médical créé avec les montants calculés
     */
    @PostMapping("/centre-sante/{centreSanteId}")
    public ResponseEntity<ActeMedicalResponse> creerActeMedical(
            @PathVariable UUID centreSanteId,
            @Valid @RequestBody ActeMedicalRequest request) {
        UUID mutuelleId = getCurrentMutuelleId();

        // Vérifier si l'acte est payé par le bénéficiaire
        if (request.payeParBeneficiaire() != null && request.payeParBeneficiaire()) {
            // Créer un acte médical payé par le bénéficiaire
            ActeMedicalResponse response = acteMedicalService.creerActeMedicalPayeeParBeneficiaire(request,
                    centreSanteId, mutuelleId);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } else {
            // Créer un acte médical remboursable par la mutuelle (comportement existant)
            ActeMedicalResponse response = acteMedicalService.creerActeMedical(request, centreSanteId, mutuelleId);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }
    }

    /**
     * Liste tous les actes médicaux de la mutuelle avec filtres optionnels
     * 
     * @param centreSanteId ID du centre de santé (optionnel)
     * @param statut        Statut de l'acte (optionnel)
     * @param dateDebut     Date de début (optionnel)
     * @param dateFin       Date de fin (optionnel)
     * @param page          Numéro de page (0-based)
     * @param size          Taille de la page
     * @param sortBy        Champ de tri (par défaut: dateActe)
     * @param sortDir       Direction du tri (asc ou desc, par défaut: desc)
     * @return Page d'actes médicaux
     */
    @GetMapping
    public ResponseEntity<Page<ActeMedicalResponse>> getActesMedicaux(
            @RequestParam(required = false) UUID centreSanteId,
            @RequestParam(required = false) StatutActeMedical statut,
            @RequestParam(required = false) LocalDate dateDebut,
            @RequestParam(required = false) LocalDate dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "dateActe") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        UUID mutuelleId = getCurrentMutuelleId();
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<ActeMedicalResponse> response = acteMedicalService.getActesMedicaux(
                mutuelleId, centreSanteId, statut, dateDebut, dateFin, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Récupère la liste des centres de santé ayant une convention active avec la
     * mutuelle
     * 
     * @param page Numéro de page (0-based)
     * @param size Taille de la page
     * @return Page de centres de santé avec conventions actives
     */
    @GetMapping("/centres-sante")
    public ResponseEntity<Page<CentreSanteConventionResponse>> getCentresSanteAvecConventions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {
        UUID mutuelleId = getCurrentMutuelleId();
        Pageable pageable = PageRequest.of(page, size, Sort.by("centreSante.nom").ascending());
        Page<CentreSanteConventionResponse> response = acteMedicalService.getCentresSanteAvecConventions(mutuelleId,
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
        UUID mutuelleId = getCurrentMutuelleId();
        ActeMedicalResponse response = acteMedicalService.getActeMedical(acteMedicalId, mutuelleId);
        return ResponseEntity.ok(response);
    }

    /**
     * Liste les actes médicaux inter-mutuels où la mutuelle est bénéficiaire avec
     * filtres optionnels
     *
     * @param mutuellePrestaireId ID de la mutuelle prestataire (optionnel)
     * @param centreSanteId       ID du centre de santé (optionnel)
     * @param statut              Statut de l'acte (optionnel)
     * @param dateDebut           Date de début de plage (optionnel)
     * @param dateFin             Date de fin de plage (optionnel)
     * @param page                Numéro de page (0-based)
     * @param size                Taille de la page
     * @param sortBy              Champ de tri (par défaut: dateActe)
     * @param sortDir             Direction du tri (asc ou desc, par défaut: desc)
     * @return Page d'actes médicaux inter-mutuels (mutuelle bénéficiaire)
     */
    @GetMapping("/inter-mutuelle/beneficiaire")
    public ResponseEntity<Page<ActeMedicalResponse>> getActesInterMedicauxBeneficiaire(
            @RequestParam(required = false) UUID mutuellePrestaireId,
            @RequestParam(required = false) UUID centreSanteId,
            @RequestParam(required = false) com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutActeMedical statut,
            @RequestParam(required = false) java.time.LocalDate dateDebut,
            @RequestParam(required = false) java.time.LocalDate dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "dateActe") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        UUID mutuelleId = getCurrentMutuelleId();
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<ActeMedicalResponse> response = acteMedicalService.getActesInterMedicauxBeneficiaire(
                mutuelleId, mutuellePrestaireId, centreSanteId, statut, dateDebut, dateFin, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Liste les actes médicaux inter-mutuels où la mutuelle est prestataire avec
     * filtres optionnels
     *
     * @param mutuelleBeneficiaireId ID de la mutuelle bénéficiaire (optionnel)
     * @param centreSanteId          ID du centre de santé (optionnel)
     * @param statut                 Statut de l'acte (optionnel)
     * @param dateDebut              Date de début de plage (optionnel)
     * @param dateFin                Date de fin de plage (optionnel)
     * @param page                   Numéro de page (0-based)
     * @param size                   Taille de la page
     * @param sortBy                 Champ de tri (par défaut: dateActe)
     * @param sortDir                Direction du tri (asc ou desc, par défaut:
     *                               desc)
     * @return Page d'actes médicaux inter-mutuels (mutuelle prestataire)
     */
    @GetMapping("/inter-mutuelle/prestataire")
    public ResponseEntity<Page<ActeMedicalResponse>> getActesInterMedicauxPrestataire(
            @RequestParam(required = false) UUID mutuelleBeneficiaireId,
            @RequestParam(required = false) UUID centreSanteId,
            @RequestParam(required = false) com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutActeMedical statut,
            @RequestParam(required = false) java.time.LocalDate dateDebut,
            @RequestParam(required = false) java.time.LocalDate dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "dateActe") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        UUID mutuelleId = getCurrentMutuelleId();
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<ActeMedicalResponse> response = acteMedicalService.getActesInterMedicauxPrestataire(
                mutuelleId, mutuelleBeneficiaireId, centreSanteId, statut, dateDebut, dateFin, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Récupère un acte médical inter-mutuel par son ID avec vérification de la
     * mutuelle
     *
     * @param acteMedicalInterMutualiteId ID de l'acte médical inter-mutuel
     * @return Détails complets de l'acte médical inter-mutuel
     */
    @GetMapping("/inter-mutuelle/{acteMedicalInterMutualiteId}")
    public ResponseEntity<ActeMedicalResponse> getActeInterMedical(@PathVariable UUID acteMedicalInterMutualiteId) {
        UUID mutuelleId = getCurrentMutuelleId();
        ActeMedicalResponse response = acteMedicalService.getActeInterMedical(acteMedicalInterMutualiteId, mutuelleId);
        return ResponseEntity.ok(response);
    }

    // ================== ACTES MÉDICAUX PAYÉS PAR BÉNÉFICIAIRES ==================

    /**
     * Liste tous les actes médicaux payés par bénéficiaires de la mutuelle avec
     * filtres optionnels et montant total perçu
     * 
     * @param centreSanteId ID du centre de santé (optionnel)
     * @param statut        Statut de l'acte (optionnel)
     * @param dateDebut     Date de début (optionnel)
     * @param dateFin       Date de fin (optionnel)
     * @param page          Numéro de page (0-based)
     * @param size          Taille de la page
     * @param sortBy        Champ de tri (par défaut: dateActe)
     * @param sortDir       Direction du tri (asc ou desc, par défaut: desc)
     * @return Réponse contenant le montant total perçu et page d'actes médicaux payés par bénéficiaires
     */
    @GetMapping("/payees-par-beneficiaires")
    public ResponseEntity<ActeMedicalPayeeParBeneficiaireResponse> getActesPayeesParBeneficiaires(
            @RequestParam(required = false) UUID centreSanteId,
            @RequestParam(required = false) LocalDate dateDebut,
            @RequestParam(required = false) LocalDate dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "dateActe") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        UUID mutuelleId = getCurrentMutuelleId();
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        ActeMedicalPayeeParBeneficiaireResponse response = acteMedicalService.getActesPayeesParBeneficiaires(
                mutuelleId, centreSanteId, dateDebut, dateFin, pageable);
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
        UUID mutuelleId = getCurrentMutuelleId();
        ActeMedicalResponse response = acteMedicalService.getActePayeeParBeneficiaire(acteMedicalId, mutuelleId);
        return ResponseEntity.ok(response);
    }

    /**
     * Marque un acte médical payé par bénéficiaire comme remboursé par la mutuelle
     * Met le booléen "estRembourseMutuelle" à true
     * 
     * @param acteMedicalId ID de l'acte médical à rembourser
     * @return Acte médical mis à jour
     */
    @PutMapping("/payees-par-beneficiaires/{acteMedicalId}/rembourser")
    public ResponseEntity<ActeMedicalResponse> marquerCommeRembourseMutuelle(@PathVariable UUID acteMedicalId) {
        UUID mutuelleId = getCurrentMutuelleId();
        ActeMedicalResponse response = acteMedicalService.marquerActeRembourseMutuelle(acteMedicalId, mutuelleId);
        return ResponseEntity.ok(response);
    }
}
