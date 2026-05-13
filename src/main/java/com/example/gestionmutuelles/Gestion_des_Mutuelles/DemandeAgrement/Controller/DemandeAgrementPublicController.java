package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Controller;

import com.example.gestionmutuelles.Enum.TypeDocumentAgrement;
import com.example.gestionmutuelles.Enum.TypeMutuelle;
import com.example.gestionmutuelles.Enum.TypeSoumettant;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.*;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Service.DemandeAgrementService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Service.FederationDemandeAgrementService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Service.MembreBureauService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Service.UnionDemandeAgrementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Controller PUBLIC pour la soumission de demandes d'agrément
 * Accessible sans authentification depuis le portail public
 */
@RestController
@RequestMapping("/api/public/demandes-agrement")
@CrossOrigin(origins = "*")
public class DemandeAgrementPublicController {

    private final DemandeAgrementService demandeAgrementService;
    private final FederationDemandeAgrementService federationDemandeAgrementService;
    private final UnionDemandeAgrementService unionDemandeAgrementService;
    private final MembreBureauService membreBureauService;

    @Value("${file.storage.membres-bureau-dir:uploads/membres-bureau}")
    private String membreBureauUploadDir;

    public DemandeAgrementPublicController(
            DemandeAgrementService demandeAgrementService,
            FederationDemandeAgrementService federationDemandeAgrementService,
            UnionDemandeAgrementService unionDemandeAgrementService,
            MembreBureauService membreBureauService) {
        this.demandeAgrementService = demandeAgrementService;
        this.federationDemandeAgrementService = federationDemandeAgrementService;
        this.unionDemandeAgrementService = unionDemandeAgrementService;
        this.membreBureauService = membreBureauService;
    }

    /**
     * ÉTAPE 1 : Créer une demande d'agrément sans les documents (upload séquentiel)
     * Retourne le demandeId et le code généré pour l'upload des documents
     */
    @PostMapping(consumes = "application/json")
    public ResponseEntity<Map<String, Object>> creerDemande(@Valid @RequestBody DemandeAgrementCreateRequest request) {
        try {
            DemandeAgrementResponse response = demandeAgrementService.creerDemande(request);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message",
                    "Demande d'agrément créée avec succès. Vous pouvez maintenant uploader les documents.");
            result.put("data", response);
            result.put("demandeId", response.getId());
            result.put("code", response.getCode());

            return ResponseEntity.status(HttpStatus.CREATED).body(result);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la création de la demande: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * ÉTAPE 2 : Uploader un document pour une demande d'agrément (upload
     * séquentiel)
     * Permet d'uploader les documents un par un
     * Le type de document est passé dans l'URL
     */
    @PostMapping(value = "/{demandeId}/documents/{typeDocument}", consumes = "multipart/form-data")
    public ResponseEntity<Map<String, Object>> uploaderDocument(
            @PathVariable UUID demandeId,
            @PathVariable String typeDocument,
            @RequestParam("file") MultipartFile file) {

        try {
            // Validation du fichier
            if (file == null || file.isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le fichier est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            if (file.getSize() > 20 * 1024 * 1024) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le fichier ne doit pas dépasser 20 MB");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            String contentType = file.getContentType();
            if (contentType == null || !isValidContentType(contentType)) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Format de fichier non autorisé. Formats acceptés: PDF, JPG, PNG, Word");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            // Convertir le type de document
            TypeDocumentAgrement type = TypeDocumentAgrement.valueOf(typeDocument);

            // Uploader le document
            demandeAgrementService.uploadDocument(demandeId, type, file);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Document '" + type.name() + "' uploadé avec succès");
            result.put("typeDocument", type.name());

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Type de document invalide ou demande non trouvée: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

        } catch (IllegalStateException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de l'upload du document: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Récupérer une demande par son ID (pour vérifier le statut)
     */
    @GetMapping("/{demandeId}")
    public ResponseEntity<Map<String, Object>> getDemandeById(@PathVariable UUID demandeId) {
        try {
            DemandeAgrementResponse response = demandeAgrementService.getDemandeById(demandeId);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", response);

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Demande non trouvée: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    /**
     * Consulter une demande par son code (ENDPOINT PUBLIC)
     */
    @GetMapping("/code/{code}")
    public ResponseEntity<Map<String, Object>> getDemandeByCode(@PathVariable String code) {
        try {
            DemandeAgrementResponse response = demandeAgrementService.getDemandeByCode(code);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", response);

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération de la demande");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Vérifie si le type de contenu est valide
     */
    private boolean isValidContentType(String contentType) {
        return contentType.equals("application/pdf") ||
                contentType.equals("image/jpeg") ||
                contentType.equals("image/jpg") ||
                contentType.equals("image/png") ||
                contentType.equals("application/msword") ||
                contentType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
    }

    // ============ ENDPOINTS FÉDÉRATION ============

    /**
     * ÉTAPE 1 : Créer une demande d'agrément pour une FÉDÉRATION
     */
    @PostMapping("/federation")
    public ResponseEntity<Map<String, Object>> creerDemandeAgrementFederation(
            @Valid @RequestBody FederationDemandeAgrementCreateRequest request) {
        try {
            FederationDemandeAgrementResponse response = federationDemandeAgrementService.creerDemande(request);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message",
                    "Demande d'agrément fédération créée avec succès. Vous pouvez maintenant uploader les documents.");
            result.put("data", response);
            result.put("demandeId", response.getId());
            result.put("code", response.getCode());

            return ResponseEntity.status(HttpStatus.CREATED).body(result);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la création de la demande: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * ÉTAPE 2 : Uploader un document pour une demande d'agrément FÉDÉRATION
     */
    @PostMapping(value = "/federation/{demandeId}/documents/{typeDocument}", consumes = "multipart/form-data")
    public ResponseEntity<Map<String, Object>> uploaderDocumentFederation(
            @PathVariable UUID demandeId,
            @PathVariable String typeDocument,
            @RequestParam("file") MultipartFile file) {

        try {
            // Validation du fichier
            if (file == null || file.isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le fichier est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            if (file.getSize() > 20 * 1024 * 1024) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le fichier ne doit pas dépasser 20 MB");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            String contentType = file.getContentType();
            if (contentType == null || !isValidContentType(contentType)) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Format de fichier non autorisé. Formats acceptés: PDF, JPG, PNG, Word");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            // Convertir le type de document
            TypeDocumentAgrement type = TypeDocumentAgrement.valueOf(typeDocument);

            // Uploader le document
            federationDemandeAgrementService.uploadDocument(demandeId, type, file);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Document '" + type.name() + "' uploadé avec succès");
            result.put("typeDocument", type.name());

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Type de document invalide ou demande non trouvée: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de l'upload du document: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Récupérer une demande FÉDÉRATION par son ID
     */
    @GetMapping("/federation/{demandeId}")
    public ResponseEntity<Map<String, Object>> getDemandeByIdFederation(@PathVariable UUID demandeId) {
        try {
            FederationDemandeAgrementResponse response = federationDemandeAgrementService.getDemandeById(demandeId);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", response);

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Demande non trouvée: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    /**
     * Consulter une demande FÉDÉRATION par son code
     */
    @GetMapping("/federation/code/{code}")
    public ResponseEntity<Map<String, Object>> getDemandeByCodeFederation(@PathVariable String code) {
        try {
            FederationDemandeAgrementResponse response = federationDemandeAgrementService.getDemandeByCode(code);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", response);

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération de la demande");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // ============ ENDPOINTS UNION ============

    /**
     * ÉTAPE 1 : Créer une demande d'agrément pour une UNION
     */
    @PostMapping("/union")
    public ResponseEntity<Map<String, Object>> creerDemandeUnion(
            @Valid @RequestBody UnionDemandeAgrementCreateRequest request) {
        try {
            UnionDemandeAgrementResponse response = unionDemandeAgrementService.creerDemande(request);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message",
                    "Demande d'agrément union créée avec succès. Vous pouvez maintenant uploader les documents.");
            result.put("data", response);
            result.put("demandeId", response.getId());
            result.put("code", response.getCode());

            return ResponseEntity.status(HttpStatus.CREATED).body(result);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la création de la demande: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * ÉTAPE 2 : Uploader un document pour une demande d'agrément UNION
     */
    @PostMapping(value = "/union/{demandeId}/documents/{typeDocument}", consumes = "multipart/form-data")
    public ResponseEntity<Map<String, Object>> uploaderDocumentUnion(
            @PathVariable UUID demandeId,
            @PathVariable String typeDocument,
            @RequestParam("file") MultipartFile file) {

        try {
            // Validation du fichier
            if (file == null || file.isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le fichier est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            if (file.getSize() > 20 * 1024 * 1024) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le fichier ne doit pas dépasser 20 MB");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            String contentType = file.getContentType();
            if (contentType == null || !isValidContentType(contentType)) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Format de fichier non autorisé. Formats acceptés: PDF, JPG, PNG, Word");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            // Convertir le type de document
            TypeDocumentAgrement type = TypeDocumentAgrement.valueOf(typeDocument);

            // Uploader le document
            unionDemandeAgrementService.uploadDocument(demandeId, type, file);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Document '" + type.name() + "' uploadé avec succès");
            result.put("typeDocument", type.name());

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Type de document invalide ou demande non trouvée: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de l'upload du document: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Récupérer une demande UNION par son ID
     */
    @GetMapping("/union/{demandeId}")
    public ResponseEntity<Map<String, Object>> getDemandeByIdUnion(@PathVariable UUID demandeId) {
        try {
            UnionDemandeAgrementResponse response = unionDemandeAgrementService.getDemandeById(demandeId);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", response);

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Demande non trouvée: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    /**
     * Consulter une demande UNION par son code
     */
    @GetMapping("/union/code/{code}")
    public ResponseEntity<Map<String, Object>> getDemandeByCodeUnion(@PathVariable String code) {
        try {
            UnionDemandeAgrementResponse response = unionDemandeAgrementService.getDemandeByCode(code);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", response);

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération de la demande");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // ============ ÉTAPE 3 : AJOUTER UN MEMBRE DU BUREAU ============

    /**
     * ÉTAPE 3 : Ajouter un membre du bureau pour une demande MUTUELLE
     * Endpoint pour ajouter UN SEUL membre du conseil d'administration
     */
    @PostMapping(value = "/{demandeId}/membres-bureau", consumes = "multipart/form-data")
    public ResponseEntity<Map<String, Object>> ajouterMembreBureauMutuelle(
            @PathVariable UUID demandeId,
            @RequestParam("nom") String nom,
            @RequestParam("prenom") String prenom,
            @RequestParam("telephone") String telephone,
            @RequestParam("fonction") String fonction,
            @RequestParam(value = "cassierFile", required = false) MultipartFile cassierFile,
            @RequestParam(value = "estAuConseilAdministration", required = false, defaultValue = "true") Boolean estAuConseilAdministration) {
        try {
            // Fichier obligatoire sauf si c'est une MUTUELLE et estAuConseilAdministration
            // == false
            boolean fichierObligatoire = !Boolean.FALSE.equals(estAuConseilAdministration);

            if (fichierObligatoire && (cassierFile == null || cassierFile.isEmpty())) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le fichier du casier judiciaire est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            if (cassierFile != null && cassierFile.getSize() > 20 * 1024 * 1024) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le fichier du casier judiciaire ne doit pas dépasser 20 MB");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            // Valider les données
            if (nom == null || nom.trim().isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le nom est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            if (prenom == null || prenom.trim().isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le prénom est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            if (telephone == null || telephone.trim().isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le téléphone est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            if (fonction == null || fonction.trim().isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "La fonction est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            // Sauvegarder le fichier si fourni
            String cassierJudiaireUrl = (cassierFile != null && !cassierFile.isEmpty())
                    ? sauvegarderFichier(cassierFile)
                    : null;

            // Ajouter le membre
            var membre = membreBureauService.ajouterMembre(
                    nom,
                    prenom,
                    telephone,
                    fonction,
                    cassierJudiaireUrl,
                    demandeId,
                    TypeSoumettant.MUTUELLE,
                    estAuConseilAdministration);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Membre du bureau ajouté avec succès");
            result.put("data", membre);

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de l'ajout du membre: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * ÉTAPE 3 : Ajouter un membre du bureau pour une demande FÉDÉRATION
     */
    @PostMapping(value = "/federation/{demandeId}/membres-bureau", consumes = "multipart/form-data")
    public ResponseEntity<Map<String, Object>> ajouterMembreBureauFederation(
            @PathVariable UUID demandeId,
            @RequestParam("nom") String nom,
            @RequestParam("prenom") String prenom,
            @RequestParam("telephone") String telephone,
            @RequestParam("fonction") String fonction,
            @RequestParam("cassierFile") MultipartFile cassierFile,
            @RequestParam(value = "estAuConseilAdministration", required = false, defaultValue = "true") Boolean estAuConseilAdministration) {
        try {
            if (cassierFile == null || cassierFile.isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le fichier du casier judiciaire est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            if (cassierFile.getSize() > 20 * 1024 * 1024) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le fichier du casier judiciaire ne doit pas dépasser 20 MB");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            // Valider les données
            if (nom == null || nom.trim().isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le nom est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            if (prenom == null || prenom.trim().isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le prénom est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            if (telephone == null || telephone.trim().isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le téléphone est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            if (fonction == null || fonction.trim().isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "La fonction est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            String cassierJudiaireUrl = sauvegarderFichier(cassierFile);

            var membre = membreBureauService.ajouterMembre(
                    nom,
                    prenom,
                    telephone,
                    fonction,
                    cassierJudiaireUrl,
                    demandeId,
                    TypeSoumettant.FEDERATION,
                    estAuConseilAdministration);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Membre du bureau ajouté avec succès");
            result.put("data", membre);

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de l'ajout du membre: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * ÉTAPE 3 : Ajouter un membre du bureau pour une demande UNION
     */
    @PostMapping(value = "/union/{demandeId}/membres-bureau", consumes = "multipart/form-data")
    public ResponseEntity<Map<String, Object>> ajouterMembreBureauUnion(
            @PathVariable UUID demandeId,
            @RequestParam("nom") String nom,
            @RequestParam("prenom") String prenom,
            @RequestParam("telephone") String telephone,
            @RequestParam("fonction") String fonction,
            @RequestParam("cassierFile") MultipartFile cassierFile,
            @RequestParam(value = "estAuConseilAdministration", required = false, defaultValue = "true") Boolean estAuConseilAdministration) {
        try {
            if (cassierFile == null || cassierFile.isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le fichier du casier judiciaire est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            if (cassierFile.getSize() > 20 * 1024 * 1024) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le fichier du casier judiciaire ne doit pas dépasser 20 MB");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            // Valider les données
            if (nom == null || nom.trim().isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le nom est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            if (prenom == null || prenom.trim().isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le prénom est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            if (telephone == null || telephone.trim().isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le téléphone est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            if (fonction == null || fonction.trim().isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "La fonction est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            String cassierJudiaireUrl = sauvegarderFichier(cassierFile);

            var membre = membreBureauService.ajouterMembre(
                    nom,
                    prenom,
                    telephone,
                    fonction,
                    cassierJudiaireUrl,
                    demandeId,
                    TypeSoumettant.UNION,
                    estAuConseilAdministration);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Membre du bureau ajouté avec succès");
            result.put("data", membre);

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de l'ajout du membre: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Utility pour sauvegarder un fichier du casier judiciaire
     */
    private String sauvegarderFichier(MultipartFile file) throws IOException {
        Path uploadPath = Paths.get(membreBureauUploadDir);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String nomFichier = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path cheminFichier = uploadPath.resolve(nomFichier);

        Files.write(cheminFichier, file.getBytes());

        return "/" + membreBureauUploadDir + "/" + nomFichier;
    }
}
