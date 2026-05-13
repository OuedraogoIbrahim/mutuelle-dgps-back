package com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.controller;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto.InitiativeMutualisteCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto.InitiativeMutualisteResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto.InitiativeMutualisteUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto.ReferentielItemDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto.ReferentielPageDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.service.InitiativeMutualisteService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/initiatives-mutuelles")
@CrossOrigin(origins = "*", maxAge = 3600)
public class InitiativeMutualisteController {

    private final InitiativeMutualisteService initiativeMutualisteService;

    public InitiativeMutualisteController(InitiativeMutualisteService initiativeMutualisteService) {
        this.initiativeMutualisteService = initiativeMutualisteService;
    }

    /**
     * Créer une nouvelle initiative mutualiste
     * 
     * @param request Données de création
     * @return Initiative mutualiste créée
     */
    @PostMapping
    public ResponseEntity<InitiativeMutualisteResponse> creerInitiativeMutualiste(
            @RequestBody InitiativeMutualisteCreateRequest request) {
        // InitiativeMutualisteResponse response =
        // initiativeMutualisteService.creerInitiativeMutualiste(request);
        // return ResponseEntity.status(HttpStatus.CREATED).body(response);
        return ResponseEntity.ok().build();
    }

    /**
     * Lister toutes les initiatives mutualistes, unions non agréées et fédérations
     * avec filtres optionnels et statistiques
     * 
     * @param type     Filtre par type (MUTUELLE, UNION, FEDERATION)
     * @param nom      Filtre par nom (recherche partielle)
     * @param pageable Paramètres de pagination
     * @return Réponse contenant la page et les statistiques
     */
    @GetMapping
    public ResponseEntity<ReferentielPageDTO> listerTousLesReferentiels(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String nom,
            Pageable pageable) {
        ReferentielPageDTO response = initiativeMutualisteService.listerTousLesReferentiels(type, nom, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Récupérer une initiative par ID et type
     * 
     * @param id   ID de l'initiative
     * @param type Type de l'initiative (MUTUELLE, FEDERATION, UNION)
     * @return Données de l'initiative selon le type
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getInitiativeMutualiste(
            @PathVariable String id,
            @RequestParam String type) {
        try {
            Object response = initiativeMutualisteService.getInitiativeByType(id, type);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(java.util.Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR"));
        } catch (Exception e) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(java.util.Map.of(
                            "success", false,
                            "message", "Erreur serveur: " + e.getMessage(),
                            "error", "SERVER_ERROR"));
        }
    }

    /**
     * Modifier une initiative mutualiste
     * 
     * @param id          ID de l'initiative
     * @param type        Type de l'initiative (MUTUELLE, FEDERATION, UNION)
     * @param requestBody Données de modification
     * @return Initiative modifiée selon le type
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> modifierInitiativeMutualiste(
            @PathVariable String id,
            @RequestParam String type,
            @RequestBody java.util.Map<String, Object> requestBody) {
        try {
            Object response = initiativeMutualisteService.modifierInitiativeByType(id, type, requestBody);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(java.util.Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR"));
        } catch (Exception e) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(java.util.Map.of(
                            "success", false,
                            "message", "Erreur serveur lors de la modification: " + e.getMessage(),
                            "error", "SERVER_ERROR",
                            "exceptionType", e.getClass().getSimpleName()));
        }
    }

    /**
     * Supprimer une initiative mutualiste
     * 
     * @param id ID de l'initiative mutualiste
     * @return Réponse confirmant la suppression
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> supprimerInitiativeMutualiste(@PathVariable String id) {
        initiativeMutualisteService.supprimerInitiativeMutualiste(id);
        return ResponseEntity.ok("Initiative mutualiste supprimée avec succès");
    }
}
