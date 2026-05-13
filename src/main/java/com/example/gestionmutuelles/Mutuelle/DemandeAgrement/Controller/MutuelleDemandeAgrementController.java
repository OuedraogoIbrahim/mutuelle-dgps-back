package com.example.gestionmutuelles.Mutuelle.DemandeAgrement.Controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Enum.DomaineActivite;
import com.example.gestionmutuelles.Enum.TypeDocumentAgrement;
import com.example.gestionmutuelles.Enum.TypeSoumettant;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.DemandeAgrementResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Service.MembreBureauService;
import com.example.gestionmutuelles.Mutuelle.DemandeAgrement.Exception.ValidationDemandeAgrementException;
import com.example.gestionmutuelles.Mutuelle.DemandeAgrement.DTO.MutuelleDemandeAgrementCreateRequest;
import com.example.gestionmutuelles.Mutuelle.DemandeAgrement.Service.MutuelleDemandeAgrementService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.Valid;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Controller pour les demandes d'agrément côté mutuelle
 * Permet aux mutuelles non agréées de soumettre leur demande
 */
@RestController
@RequestMapping("/api/v1/mutuelle/demande-agrement")
@PreAuthorize("hasRole('GESTIONNAIRE_MUTUELLE')")
public class MutuelleDemandeAgrementController {

    private final MutuelleDemandeAgrementService mutuelleDemandeAgrementService;
    private final MutuelleRepository mutuelleRepository;
    private final MembreBureauService membreBureauService;

    @org.springframework.beans.factory.annotation.Value("${file.storage.membres-bureau-dir:uploads/membres-bureau}")
    private String membreBureauUploadDir;

    public MutuelleDemandeAgrementController(MutuelleDemandeAgrementService mutuelleDemandeAgrementService,
            MutuelleRepository mutuelleRepository,
            MembreBureauService membreBureauService) {
        this.mutuelleDemandeAgrementService = mutuelleDemandeAgrementService;
        this.mutuelleRepository = mutuelleRepository;
        this.membreBureauService = membreBureauService;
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
     * ÉTAPE 1 : Créer une demande d'agrément pour la mutuelle connectée
     * Les informations de la mutuelle sont pré-remplies automatiquement
     * Requiert les trois champs obligatoires : numeroArticle, dateSignature,
     * numeroArrete
     * Retourne le demandeId pour l'upload des documents
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> creerDemande(
            @Valid @RequestBody MutuelleDemandeAgrementCreateRequest request) {
        try {
            UUID mutuelleId = getCurrentMutuelleId();
            DemandeAgrementResponse response = mutuelleDemandeAgrementService.creerDemandePourMutuelle(mutuelleId,
                    request);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message",
                    "Demande d'agrément créée avec succès. Vous pouvez maintenant uploader les 6 documents requis.");
            result.put("data", response);
            result.put("demandeId", response.getId());
            result.put("code", response.getCode());

            return ResponseEntity.status(HttpStatus.CREATED).body(result);

        } catch (ValidationDemandeAgrementException e) {
            // Erreurs de validation (mutuelle déjà agréée, demande en cours)
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", e.getMessage());
            result.put("raison", e.getRaison());
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la création de la demande: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * ÉTAPE 2 : Uploader un document pour la demande d'agrément
     * Upload séquentiel des 6 documents requis
     * 
     * Types de documents:
     * - STATUTS
     * - REGLEMENT_INTERIEUR
     * - PROCES_VERBAL_AG
     * - LISTE_MEMBRES_BUREAU
     * - ETATS_FINANCIERS
     * - CARTE_NINA_PRESIDENT
     */
    @PostMapping("/{demandeId}/documents/{typeDocument}")
    public ResponseEntity<Map<String, Object>> uploaderDocument(
            @PathVariable UUID demandeId,
            @PathVariable String typeDocument,
            @RequestParam("file") MultipartFile file) {

        try {
            UUID mutuelleId = getCurrentMutuelleId();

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
            mutuelleDemandeAgrementService.uploaderDocument(mutuelleId, demandeId, type, file);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Document '" + getLibelleDocument(type) + "' uploadé avec succès");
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
     * Récupérer la demande d'agrément de la mutuelle connectée
     * 
     * Vérifications dans l'ordre :
     * 1. Récupérer la demande d'agrément (dernière) si elle existe
     * 2. Si pas de demande mais mutuelle agréée → success: true, raison:
     * "est_agree"
     * 3. Si pas de demande et mutuelle non agréée → success: true, raison:
     * "aucune_demande"
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getMaDemande() {
        try {
            UUID mutuelleId = getCurrentMutuelleId();

            // Récupérer la mutuelle
            var mutuelle = mutuelleRepository.findById(mutuelleId)
                    .orElseThrow(() -> new IllegalArgumentException("Mutuelle non trouvée"));

            // ÉTAPE 1 : Essayer de récupérer la demande d'agrément
            try {
                DemandeAgrementResponse response = mutuelleDemandeAgrementService.getDemandeByMutuelle(mutuelleId);

                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("data", response);
                // Ajouter un flag indiquant si la mutuelle est agréée
                result.put("estAgreee", mutuelle.getEstAgreee());

                return ResponseEntity.ok(result);

            } catch (IllegalArgumentException e) {
                // ÉTAPE 2 : Pas de demande trouvée
                // Vérifier si la mutuelle est agréée malgré tout
                if (Boolean.TRUE.equals(mutuelle.getEstAgreee())) {
                    Map<String, Object> result = new HashMap<>();
                    result.put("success", true);
                    result.put("message", "Votre mutuelle est déjà agréée.");
                    result.put("raison", "est_agree");
                    return ResponseEntity.ok(result);
                }

                // ÉTAPE 3 : Pas de demande et mutuelle non agréée
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("message", e.getMessage());
                result.put("raison", "aucune_demande");
                return ResponseEntity.ok(result);
            }

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération de la demande: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Valide le type de contenu du fichier
     */
    private boolean isValidContentType(String contentType) {
        return contentType.equals("application/pdf") ||
                contentType.equals("image/jpeg") ||
                contentType.equals("image/jpg") ||
                contentType.equals("image/png") ||
                contentType.equals("application/msword") ||
                contentType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
    }

    /**
     * Retourne le libellé lisible du type de document
     */
    private String getLibelleDocument(TypeDocumentAgrement type) {
        return switch (type) {
            case DEMANDE_AGREMENT -> "Demande d'agrément";
            case PROCES_VERBAL_AG -> "Procès-verbal de l'AG";
            case CASIER_JUDICIAIRE -> "Casiers judiciaires";
            case RAPPORT_FAISABILITE -> "Rapport de faisabilité";
            case STATUTS_MUTUELLE -> "Statuts de la mutuelle";
            case REGLEMENT_INTERIEUR -> "Règlement intérieur";
        };
    }

    /**
     * Télécharger un document de la demande
     */
    @GetMapping("/{demandeId}/documents/{documentId}/download")
    public ResponseEntity<Resource> telechargerDocument(
            @PathVariable UUID demandeId,
            @PathVariable UUID documentId) {
        try {
            UUID mutuelleId = getCurrentMutuelleId();

            Map<String, Object> result = mutuelleDemandeAgrementService
                    .telechargerDocument(mutuelleId, demandeId, documentId);

            Resource resource = (Resource) result.get("resource");
            String nomFichier = (String) result.get("nomFichier");
            String contentType = (String) result.get("contentType");

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + nomFichier + "\"")
                    .body(resource);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * Prévisualiser un document de la demande (affichage inline)
     */
    @GetMapping("/{demandeId}/documents/{documentId}/preview")
    public ResponseEntity<Resource> previsualiserDocument(
            @PathVariable UUID demandeId,
            @PathVariable UUID documentId) {
        try {
            UUID mutuelleId = getCurrentMutuelleId();

            Map<String, Object> result = mutuelleDemandeAgrementService
                    .telechargerDocument(mutuelleId, demandeId, documentId);

            Resource resource = (Resource) result.get("resource");
            String nomFichier = (String) result.get("nomFichier");
            String contentType = (String) result.get("contentType");

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + nomFichier + "\"")
                    .body(resource);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * ÉTAPE 3 : Ajouter un membre du bureau pour une demande d'agrément
     * Endpoint pour ajouter UN SEUL membre du conseil d'administration
     */
    @PostMapping(value = "/{demandeId}/membres-bureau", consumes = "multipart/form-data")
    public ResponseEntity<Map<String, Object>> ajouterMembreBureau(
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

            // Ajouter le membre via le service public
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
