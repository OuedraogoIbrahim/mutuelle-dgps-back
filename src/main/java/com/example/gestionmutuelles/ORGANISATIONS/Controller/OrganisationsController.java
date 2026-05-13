package com.example.gestionmutuelles.ORGANISATIONS.Controller;

import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.ORGANISATIONS.Service.OrganisationsService;
import com.example.gestionmutuelles.ORGANISATIONS.DTO.MutuelleDetailDTO;
import com.example.gestionmutuelles.centre_sante.CentreSanteRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Service.FederationDemandeAgrementService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Service.UnionDemandeAgrementService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.FederationDemandeAgrementResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.UnionDemandeAgrementResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.FederationDemandeAgrementCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.UnionDemandeAgrementCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Service.FederationService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.DTO.FederationResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.Service.UnionService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.DTO.UnionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/organisations")
public class OrganisationsController {

    private final OrganisationsService organisationsService;
    private final CentreSanteRepository centreSanteRepository;
    private final FederationDemandeAgrementService federationDemandeAgrementService;
    private final UnionDemandeAgrementService unionDemandeAgrementService;
    private final FederationService federationService;
    private final UnionService unionService;

    public OrganisationsController(OrganisationsService organisationsService,
            CentreSanteRepository centreSanteRepository,
            FederationDemandeAgrementService federationDemandeAgrementService,
            UnionDemandeAgrementService unionDemandeAgrementService,
            FederationService federationService,
            UnionService unionService) {
        this.organisationsService = organisationsService;
        this.centreSanteRepository = centreSanteRepository;
        this.federationDemandeAgrementService = federationDemandeAgrementService;
        this.unionDemandeAgrementService = unionDemandeAgrementService;
        this.federationService = federationService;
        this.unionService = unionService;
    }

    /**
     * Récupère les mutuelles rattachées à l'organisation de l'utilisateur connecté
     * 
     * Les rôles supportés:
     * - UTILISATEUR_FEDERATION: retourne mutuelles des unions de la fédération
     * - UTILISATEUR_UNION: retourne mutuelles de l'union
     * - UTILISATEUR_STRUCTURE_APPUI: retourne mutuelles de la structure d'appui
     * 
     * Paramètres optionnels:
     * - nom: filtre par nom de la mutuelle (non sensible à la casse, recherche
     * partielle)
     * - abbreviation: filtre par abréviation de la mutuelle (non sensible à la
     * casse, recherche partielle)
     * 
     * GET /api/v1/organisations/mutuelles
     * GET /api/v1/organisations/mutuelles?nom=AMUVI
     * GET /api/v1/organisations/mutuelles?abbreviation=AMU
     */
    @GetMapping("/mutuelles")
    public ResponseEntity<?> getMutuelles(
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) String abbreviation) {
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

            // Vérifier que le rôle est valide
            if (!("UTILISATEUR_FEDERATION".equals(roleName)
                    || "UTILISATEUR_UNION".equals(roleName)
                    || "UTILISATEUR_STRUCTURE_APPUI".equals(roleName))) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Ce rôle n'a pas accès à cette fonctionnalité",
                        "error", "FORBIDDEN"));
            }

            // Récupérer les mutuelles
            List<Mutuelle> mutuelles = organisationsService.getMutuellespourOrganisation(user, nom, abbreviation);

            // Construire la réponse
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Mutuelles récupérées avec succès");
            response.put("data", mutuelles);
            response.put("count", mutuelles.size());
            response.put("role", roleName);

            // Ajouter l'ID de l'organisation correspondante
            if ("UTILISATEUR_FEDERATION".equals(roleName)) {
                response.put("federationId", user.getFederationId());
            } else if ("UTILISATEUR_UNION".equals(roleName)) {
                response.put("unionId", user.getUnionId());
            } else if ("UTILISATEUR_STRUCTURE_APPUI".equals(roleName)) {
                response.put("structureAppuiId", user.getStructureAppuiId());
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "Erreur lors de la récupération des mutuelles",
                    "error", "INTERNAL_ERROR",
                    "details", e.getMessage()));
        }
    }

    /**
     * Récupère les détails d'une mutuelle avec statistiques
     * 
     * Affiche:
     * - Informations de la mutuelle
     * - Total adhérents
     * - Total personnes à charge
     * - Total bénéficiaires (adhérents + personnes à charge)
     * - Total bénéficiaires avec cotisations à jour
     * - Liste des packs
     * - Total des packs
     * - Total centres de santé associés
     * 
     * GET /api/v1/organisations/mutuelles/{id}
     */
    @GetMapping("/mutuelles/{id}")
    public ResponseEntity<?> getMutuelleDetail(@PathVariable UUID id) {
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

            // Vérifier que le rôle est valide
            if (!("UTILISATEUR_FEDERATION".equals(roleName)
                    || "UTILISATEUR_UNION".equals(roleName)
                    || "UTILISATEUR_STRUCTURE_APPUI".equals(roleName))) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Ce rôle n'a pas accès à cette fonctionnalité",
                        "error", "FORBIDDEN"));
            }

            // Vérifier que la mutuelle appartient à l'organisation de l'utilisateur
            List<Mutuelle> mutuellesToUser = organisationsService.getMutuellespourOrganisation(user, null, null);
            boolean hasAccess = mutuellesToUser.stream()
                    .anyMatch(m -> m.getId().equals(id));

            if (!hasAccess) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Vous n'avez pas accès à cette mutuelle",
                        "error", "FORBIDDEN"));
            }

            // Récupérer les détails de la mutuelle
            MutuelleDetailDTO mutuelleDetail = organisationsService.getMutuelleDetail(id);

            if (mutuelleDetail == null) {
                return ResponseEntity.status(404).body(Map.of(
                        "success", false,
                        "message", "Mutuelle non trouvée",
                        "error", "NOT_FOUND"));
            }

            // Construire la réponse
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Détails de la mutuelle récupérés avec succès");
            response.put("data", mutuelleDetail);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "Erreur lors de la récupération des détails de la mutuelle",
                    "error", "INTERNAL_ERROR",
                    "details", e.getMessage()));
        }
    }

    /**
     * Récupère tous les centres de santé
     * 
     * GET /api/v1/organisations/centres-sante
     */
    @GetMapping("/centres-sante")
    public ResponseEntity<?> getAllCentresSante() {
        try {
            List<CentreSante> centresSante = centreSanteRepository.findAll();

            // Construire la réponse
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Centres de santé récupérés avec succès");
            response.put("data", centresSante);
            response.put("count", centresSante.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "Erreur lors de la récupération des centres de santé",
                    "error", "INTERNAL_ERROR",
                    "details", e.getMessage()));
        }
    }

    /**
     * Récupère la dernière demande d'agrément de la fédération ou union connectée
     * 
     * Retourne:
     * - Si demande existe: FederationDemandeAgrementResponse ou
     * UnionDemandeAgrementResponse
     * - Si organisation agréée: message "est_agree"
     * - Si aucune demande: message "aucune_demande"
     * 
     * GET /api/v1/organisations/demande-agrement
     */
    @GetMapping("/demande-agrement")
    @PreAuthorize("hasAnyRole('UTILISATEUR_FEDERATION', 'UTILISATEUR_UNION')")
    public ResponseEntity<Map<String, Object>> getDemandeAgrement() {
        try {
            User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

            if (user == null || user.getRole() == null) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Utilisateur non authentifié",
                        "error", "UNAUTHORIZED"));
            }

            String roleName = user.getRole().getNom();

            // Vérifier que le rôle est valide
            if (!("UTILISATEUR_FEDERATION".equals(roleName) || "UTILISATEUR_UNION".equals(roleName))) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Ce rôle n'a pas accès à cette fonctionnalité",
                        "error", "FORBIDDEN"));
            }

            // Récupérer la demande selon le rôle
            if ("UTILISATEUR_FEDERATION".equals(roleName)) {
                UUID federationId = user.getFederationId();
                if (federationId == null) {
                    return ResponseEntity.status(400).body(Map.of(
                            "success", false,
                            "message", "Aucune fédération associée à ce compte",
                            "error", "BAD_REQUEST"));
                }

                FederationDemandeAgrementResponse demande = federationDemandeAgrementService
                        .getDemandeByFederation(federationId);

                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("data", demande);
                result.put("federationId", federationId);
                return ResponseEntity.ok(result);

            } else { // UTILISATEUR_UNION
                UUID unionId = user.getUnionId();
                if (unionId == null) {
                    return ResponseEntity.status(400).body(Map.of(
                            "success", false,
                            "message", "Aucune union associée à ce compte",
                            "error", "BAD_REQUEST"));
                }

                UnionDemandeAgrementResponse demande = unionDemandeAgrementService
                        .getDemandeByUnion(unionId);

                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("data", demande);
                result.put("unionId", unionId);
                return ResponseEntity.ok(result);
            }

        } catch (IllegalArgumentException e) {
            // Pas de demande trouvée
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", e.getMessage());
            result.put("raison", "aucune_demande");
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "Erreur lors de la récupération de la demande d'agrément: " + e.getMessage(),
                    "error", "INTERNAL_ERROR"));
        }
    }

    /**
     * Crée et soumet une demande d'agrément pour la fédération ou union connectée
     * 
     * Le frontend doit fournir uniquement:
     * - numeroArrete: Le numéro d'arrêté
     * - dateSignature: La date de signature
     * - numeroArticle: Le numéro d'article
     * 
     * Le reste des données (intitule, email, adresse, etc.) est récupéré depuis
     * l'entité Federation ou Union correspondante en base de données
     * 
     * POST /api/v1/organisations/demande-agrement
     */
    @PostMapping("/demande-agrement")
    @PreAuthorize("hasAnyRole('UTILISATEUR_FEDERATION', 'UTILISATEUR_UNION')")
    public ResponseEntity<Map<String, Object>> soumettreDemandeAgrement(
            @Valid @RequestBody Map<String, Object> request) {
        try {
            User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

            if (user == null || user.getRole() == null) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Utilisateur non authentifié",
                        "error", "UNAUTHORIZED"));
            }

            String roleName = user.getRole().getNom();

            // Vérifier que le rôle est valide
            if (!("UTILISATEUR_FEDERATION".equals(roleName) || "UTILISATEUR_UNION".equals(roleName))) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Ce rôle n'a pas accès à cette fonctionnalité",
                        "error", "FORBIDDEN"));
            }

            // Soumettre la demande selon le rôle
            if ("UTILISATEUR_FEDERATION".equals(roleName)) {
                UUID federationId = user.getFederationId();
                if (federationId == null) {
                    return ResponseEntity.status(400).body(Map.of(
                            "success", false,
                            "message", "Aucune fédération associée à ce compte",
                            "error", "BAD_REQUEST"));
                }

                // Récupérer les données de la fédération depuis la BDD
                FederationResponse federationData = federationService.getFederation(federationId);

                // Convertir la requête en FederationDemandeAgrementCreateRequest avec données
                // de la BDD
                FederationDemandeAgrementCreateRequest federationRequest = convertirMapToFederationRequest(request,
                        federationData);
                FederationDemandeAgrementResponse demande = federationDemandeAgrementService
                        .creerDemande(federationRequest);

                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("message", "Demande d'agrément créée et soumise avec succès");
                result.put("data", demande);
                result.put("demandeId", demande.getId());
                result.put("code", demande.getCode());
                result.put("federationId", federationId);

                return ResponseEntity.status(HttpStatus.CREATED).body(result);

            } else { // UTILISATEUR_UNION
                UUID unionId = user.getUnionId();
                if (unionId == null) {
                    return ResponseEntity.status(400).body(Map.of(
                            "success", false,
                            "message", "Aucune union associée à ce compte",
                            "error", "BAD_REQUEST"));
                }

                // Récupérer les données de l'union depuis la BDD
                UnionResponse unionData = unionService.getUnion(unionId);

                // Convertir la requête en UnionDemandeAgrementCreateRequest avec données de la
                // BDD
                UnionDemandeAgrementCreateRequest unionRequest = convertirMapToUnionRequest(request, unionData);
                UnionDemandeAgrementResponse demande = unionDemandeAgrementService.creerDemande(unionRequest);

                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("message", "Demande d'agrément créée et soumise avec succès");
                result.put("data", demande);
                result.put("demandeId", demande.getId());
                result.put("code", demande.getCode());
                result.put("unionId", unionId);

                return ResponseEntity.status(HttpStatus.CREATED).body(result);
            }

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            error.put("error", "INVALID_REQUEST");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "Erreur lors de la création de la demande d'agrément: " + e.getMessage(),
                    "error", "INTERNAL_ERROR"));
        }
    }

    /**
     * Utilitaire pour convertir une map en FederationDemandeAgrementCreateRequest
     * Utilise les données de la fédération depuis la BDD
     */
    private FederationDemandeAgrementCreateRequest convertirMapToFederationRequest(
            Map<String, Object> map, FederationResponse federationData) {
        FederationDemandeAgrementCreateRequest request = new FederationDemandeAgrementCreateRequest();

        // Récupérer les données depuis la fédération
        request.setNom(federationData.getNom());
        request.setSigle(federationData.getSigle());
        request.setEmail(federationData.getEmail());
        request.setAdresse(federationData.getAdresse());
        request.setSiege(federationData.getSiege());
        request.setTelephone(federationData.getTelephone());
        request.setNumeroImmatriculation(federationData.getNumeroImmatriculation());

        // Récupérer les 3 champs fournis par le frontend
        request.setNumeroArrete((String) map.get("numeroArrete"));
        request.setNumeroArticle((String) map.get("numeroArticle"));

        // Gérer la date
        if (map.get("dateSignature") != null) {
            request.setDateSignature((java.time.LocalDate) map.get("dateSignature"));
        }

        return request;
    }

    /**
     * Utilitaire pour convertir une map en UnionDemandeAgrementCreateRequest
     * Utilise les données de l'union depuis la BDD
     */
    private UnionDemandeAgrementCreateRequest convertirMapToUnionRequest(
            Map<String, Object> map, UnionResponse unionData) {
        UnionDemandeAgrementCreateRequest request = new UnionDemandeAgrementCreateRequest();

        // Récupérer les données depuis l'union
        request.setIntitule(unionData.getIntitule());
        request.setAbreviation(unionData.getAbreviation());
        request.setEmail(unionData.getEmail());
        request.setAdresse(unionData.getAdresse());
        request.setTelephone(unionData.getTelephone());
        request.setRegionId(unionData.getRegionId());
        request.setFederationId(unionData.getFederationId());
        request.setNumeroImmatriculation(unionData.getNumeroImmatriculation());

        // Récupérer les 3 champs fournis par le frontend
        request.setNumeroArrete((String) map.get("numeroArrete"));
        request.setNumeroArticle((String) map.get("numeroArticle"));

        // Gérer la date
        if (map.get("dateSignature") != null) {
            request.setDateSignature((java.time.LocalDate) map.get("dateSignature"));
        }

        request.setStatut(true); // Défaut à true
        return request;
    }
}
