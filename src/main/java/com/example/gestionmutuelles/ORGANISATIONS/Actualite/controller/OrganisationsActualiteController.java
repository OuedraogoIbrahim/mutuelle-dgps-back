package com.example.gestionmutuelles.ORGANISATIONS.Actualite.controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Enum.TypeSoumettant;
import com.example.gestionmutuelles.ORGANISATIONS.Actualite.dto.OrganisationsActualiteCreateDTO;
import com.example.gestionmutuelles.ORGANISATIONS.Actualite.dto.OrganisationsActualiteDTO;
import com.example.gestionmutuelles.ORGANISATIONS.Actualite.dto.OrganisationsActualiteUpdateDTO;
import com.example.gestionmutuelles.ORGANISATIONS.Actualite.service.OrganisationsActualiteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * API REST pour gérer les actualités des organisations (Federation, Union,
 * StructureAppui)
 */
@RestController
@RequestMapping("/api/v1/organisations/actualites")
public class OrganisationsActualiteController {

    private final OrganisationsActualiteService actualiteService;
    private final ObjectMapper objectMapper;

    public OrganisationsActualiteController(
            OrganisationsActualiteService actualiteService,
            ObjectMapper objectMapper) {
        this.actualiteService = actualiteService;
        this.objectMapper = objectMapper;
    }

    /**
     * Crée une nouvelle actualité pour l'organisation de l'utilisateur
     * 
     * POST /api/v1/organisations/actualites
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> creerActualite(
            @RequestPart("actualite") String actualiteJson,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        try {
            // Récupérer l'utilisateur connecté
            User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

            if (user == null || user.getRole() == null) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Utilisateur non authentifié",
                        "error", "UNAUTHORIZED"));
            }

            String roleName = user.getRole().getNom();
            TypeSoumettant typeSoumettant = null;
            UUID soumettantId = null;

            // Déterminer le type et l'ID de l'organisation selon le rôle
            if ("UTILISATEUR_FEDERATION".equals(roleName)) {
                typeSoumettant = TypeSoumettant.FEDERATION;
                soumettantId = user.getFederationId();
            } else if ("UTILISATEUR_UNION".equals(roleName)) {
                typeSoumettant = TypeSoumettant.UNION;
                soumettantId = user.getUnionId();
            } else if ("UTILISATEUR_STRUCTURE_APPUI".equals(roleName)) {
                typeSoumettant = TypeSoumettant.STRUCTURE_APPUI;
                soumettantId = user.getStructureAppuiId();
            } else {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Ce rôle n'a pas accès à cette fonctionnalité",
                        "error", "FORBIDDEN"));
            }

            if (soumettantId == null) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Organization ID not associated with user",
                        "error", "FORBIDDEN"));
            }

            // Convertir le JSON en DTO
            ObjectMapper objectMapper = new ObjectMapper();
            OrganisationsActualiteCreateDTO createDTO = objectMapper.readValue(actualiteJson,
                    OrganisationsActualiteCreateDTO.class);

            // Créer l'actualité
            OrganisationsActualiteDTO actualiteDTO = actualiteService.creerActualite(
                    createDTO, typeSoumettant, soumettantId, image);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Actualité créée avec succès");
            response.put("data", actualiteDTO);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "Erreur lors de la création de l'actualité",
                    "error", e.getMessage()));
        }
    }

    /**
     * Récupère les actualités de l'organisation de l'utilisateur
     * 
     * GET /api/v1/organisations/actualites?page=0&size=10
     */
    @GetMapping
    public ResponseEntity<?> getActualites(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            // Récupérer l'utilisateur connecté
            User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

            if (user == null || user.getRole() == null) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Utilisateur non authentifié",
                        "error", "UNAUTHORIZED"));
            }

            String roleName = user.getRole().getNom();
            TypeSoumettant typeSoumettant = null;
            UUID soumettantId = null;

            // Déterminer le type et l'ID de l'organisation selon le rôle
            if ("UTILISATEUR_FEDERATION".equals(roleName)) {
                typeSoumettant = TypeSoumettant.FEDERATION;
                soumettantId = user.getFederationId();
            } else if ("UTILISATEUR_UNION".equals(roleName)) {
                typeSoumettant = TypeSoumettant.UNION;
                soumettantId = user.getUnionId();
            } else if ("UTILISATEUR_STRUCTURE_APPUI".equals(roleName)) {
                typeSoumettant = TypeSoumettant.STRUCTURE_APPUI;
                soumettantId = user.getStructureAppuiId();
            } else {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Ce rôle n'a pas accès à cette fonctionnalité",
                        "error", "FORBIDDEN"));
            }

            if (soumettantId == null) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Organization ID not associated with user",
                        "error", "FORBIDDEN"));
            }

            Pageable pageable = PageRequest.of(page, size);
            Page<OrganisationsActualiteDTO> actualites = actualiteService.getActualites(
                    typeSoumettant, soumettantId, pageable);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Actualités récupérées avec succès");
            response.put("data", actualites.getContent());
            response.put("totalElements", actualites.getTotalElements());
            response.put("totalPages", actualites.getTotalPages());
            response.put("currentPage", page);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "Erreur lors de la récupération des actualités",
                    "error", e.getMessage()));
        }
    }

    /**
     * Met à jour une actualité
     * 
     * PUT /api/v1/organisations/actualites/{actualiteId}
     */
    @PutMapping(value = "/{actualiteId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> mettreAJourActualite(
            @PathVariable UUID actualiteId,
            @RequestPart("actualite") String actualiteJson,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        try {
            // Récupérer l'utilisateur connecté
            User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

            if (user == null || user.getRole() == null) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Utilisateur non authentifié",
                        "error", "UNAUTHORIZED"));
            }

            String roleName = user.getRole().getNom();
            UUID soumettantId = null;

            // Déterminer l'ID de l'organisation selon le rôle
            if ("UTILISATEUR_FEDERATION".equals(roleName)) {
                soumettantId = user.getFederationId();
            } else if ("UTILISATEUR_UNION".equals(roleName)) {
                soumettantId = user.getUnionId();
            } else if ("UTILISATEUR_STRUCTURE_APPUI".equals(roleName)) {
                soumettantId = user.getStructureAppuiId();
            } else {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Ce rôle n'a pas accès à cette fonctionnalité",
                        "error", "FORBIDDEN"));
            }

            if (soumettantId == null) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Organization ID not associated with user",
                        "error", "FORBIDDEN"));
            }

            // Parser le JSON de l'actualité
            OrganisationsActualiteUpdateDTO updateDTO;
            try {
                updateDTO = objectMapper.readValue(actualiteJson, OrganisationsActualiteUpdateDTO.class);
            } catch (Exception e) {
                return ResponseEntity.status(400).body(Map.of(
                        "success", false,
                        "message", "JSON invalide pour actualite",
                        "error", "INVALID_JSON"));
            }

            // Mettre à jour l'actualité
            OrganisationsActualiteDTO actualiteDTO = actualiteService.mettreAJourActualite(
                    actualiteId, updateDTO, soumettantId, image);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Actualité mise à jour avec succès");
            response.put("data", actualiteDTO);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(403).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "FORBIDDEN"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "Erreur lors de la mise à jour de l'actualité",
                    "error", e.getMessage()));
        }
    }

    /**
     * Soumet une actualité pour validation
     * 
     * POST /api/v1/organisations/actualites/{actualiteId}/soumettre
     */
    @PostMapping("/{actualiteId}/soumettre")
    public ResponseEntity<?> soumettreActualite(@PathVariable UUID actualiteId) {
        try {
            // Récupérer l'utilisateur connecté
            User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

            if (user == null || user.getRole() == null) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Utilisateur non authentifié",
                        "error", "UNAUTHORIZED"));
            }

            String roleName = user.getRole().getNom();
            UUID soumettantId = null;

            // Déterminer l'ID de l'organisation selon le rôle
            if ("UTILISATEUR_FEDERATION".equals(roleName)) {
                soumettantId = user.getFederationId();
            } else if ("UTILISATEUR_UNION".equals(roleName)) {
                soumettantId = user.getUnionId();
            } else if ("UTILISATEUR_STRUCTURE_APPUI".equals(roleName)) {
                soumettantId = user.getStructureAppuiId();
            } else {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Ce rôle n'a pas accès à cette fonctionnalité",
                        "error", "FORBIDDEN"));
            }

            if (soumettantId == null) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Organization ID not associated with user",
                        "error", "FORBIDDEN"));
            }

            // Soumettre l'actualité
            OrganisationsActualiteDTO actualiteDTO = actualiteService.soumettreActualite(
                    actualiteId, soumettantId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Actualité soumise avec succès pour validation");
            response.put("data", actualiteDTO);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(403).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "FORBIDDEN"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "Erreur lors de la publication de l'actualité",
                    "error", e.getMessage()));
        }
    }

    /**
     * Supprime une actualité
     * 
     * DELETE /api/v1/organisations/actualites/{actualiteId}
     */
    @DeleteMapping("/{actualiteId}")
    public ResponseEntity<?> supprimerActualite(@PathVariable UUID actualiteId) {
        try {
            // Récupérer l'utilisateur connecté
            User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

            if (user == null || user.getRole() == null) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Utilisateur non authentifié",
                        "error", "UNAUTHORIZED"));
            }

            String roleName = user.getRole().getNom();
            UUID soumettantId = null;

            // Déterminer l'ID de l'organisation selon le rôle
            if ("UTILISATEUR_FEDERATION".equals(roleName)) {
                soumettantId = user.getFederationId();
            } else if ("UTILISATEUR_UNION".equals(roleName)) {
                soumettantId = user.getUnionId();
            } else if ("UTILISATEUR_STRUCTURE_APPUI".equals(roleName)) {
                soumettantId = user.getStructureAppuiId();
            } else {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Ce rôle n'a pas accès à cette fonctionnalité",
                        "error", "FORBIDDEN"));
            }

            if (soumettantId == null) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Organization ID not associated with user",
                        "error", "FORBIDDEN"));
            }

            // Supprimer l'actualité
            actualiteService.supprimerActualite(actualiteId, soumettantId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Actualité supprimée avec succès");

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(403).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "FORBIDDEN"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "Erreur lors de la suppression de l'actualité",
                    "error", e.getMessage()));
        }
    }
}
