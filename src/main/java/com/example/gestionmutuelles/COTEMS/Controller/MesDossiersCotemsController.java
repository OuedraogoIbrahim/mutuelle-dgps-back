package com.example.gestionmutuelles.COTEMS.Controller;

import com.example.gestionmutuelles.COTEMS.DTO.*;
import com.example.gestionmutuelles.COTEMS.Service.AssignationDossierService;
import com.example.gestionmutuelles.COTEMS.Service.CommentaireDossierService;
import com.example.gestionmutuelles.Config.JwtTokenProvider;
import com.example.gestionmutuelles.Entity.AssignationDossierCotems;
import com.example.gestionmutuelles.Entity.DocumentAgrement;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.DemandeAgrementResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Service.DemandeAgrementService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Controller pour les utilisateurs COTEMS assignés à des dossiers
 * Accessible aux UTILISATEUR_COTEMS et ADMIN_DGPS
 */
@RestController
@RequestMapping("/api/v1/cotems/mes-dossiers")
@PreAuthorize("hasAnyRole('ADMIN_DGPS', 'SUPER_ADMIN', 'UTILISATEUR_COTEMS')")
public class MesDossiersCotemsController {

    private final AssignationDossierService assignationService;
    private final CommentaireDossierService commentaireService;
    private final DemandeAgrementService demandeAgrementService;
    private final JwtTokenProvider jwtTokenProvider;

    public MesDossiersCotemsController(
            AssignationDossierService assignationService,
            CommentaireDossierService commentaireService,
            DemandeAgrementService demandeAgrementService,
            JwtTokenProvider jwtTokenProvider) {
        this.assignationService = assignationService;
        this.commentaireService = commentaireService;
        this.demandeAgrementService = demandeAgrementService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /**
     * Lister tous mes dossiers assignés avec pagination et filtres optionnels
     * GET /api/v1/cotems/mes-dossiers?nom=mutuelle&statut=EN_ATTENTE&page=0&size=10
     */
    @GetMapping
    public ResponseEntity<Page<MesDossiersResponse>> listerMesDossiers(
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) com.example.gestionmutuelles.Enum.StatutDemandeAgrement statut,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestHeader("Authorization") String token) {

        UUID userId = jwtTokenProvider.getUserIdFromToken(token.replace("Bearer ", ""));

        // Créer Pageable avec tri par date d'assignation descendante
        Pageable pageable = PageRequest.of(page, size, Sort.by("dateAssignation").descending());

        // Utiliser la méthode avec filtres si au moins un filtre est fourni
        Page<MesDossiersResponse> dossiers;
        if (nom != null || statut != null) {
            dossiers = assignationService.listerMesDossiersWithFilters(userId, nom, statut, pageable);
        } else {
            dossiers = assignationService.listerMesDossiersPaginated(userId, pageable);
        }

        // Enrichir avec le nombre de commentaires et l'existence de la synthèse
        dossiers.forEach(dossier -> {
            long nbCommentaires = commentaireService.compterCommentaires(dossier.getDemandeAgrementId());
            boolean syntheseExiste = commentaireService.syntheseExiste(dossier.getDemandeAgrementId());

            dossier.setNombreCommentaires(nbCommentaires);
            dossier.setSyntheseExiste(syntheseExiste);
        });

        return ResponseEntity.ok(dossiers);
    }

    /**
     * Récupérer les détails d'un dossier assigné
     * GET /api/v1/cotems/mes-dossiers/{demandeId}
     */
    @GetMapping("/{demandeId}")
    public ResponseEntity<Map<String, Object>> getDossierDetails(
            @PathVariable UUID demandeId,
            @RequestHeader("Authorization") String token) {

        UUID userId = jwtTokenProvider.getUserIdFromToken(token.replace("Bearer ", ""));

        // Vérifier et récupérer l'assignation
        AssignationDossierCotems assignation = assignationService.getAssignationAvecDocuments(demandeId, userId);

        // Récupérer les détails de la demande de manière polymorphe
        Map<String, Object> demandeDetails = assignationService.getDemandeDetailsPolymorphe(demandeId);

        // Préparer la réponse
        Map<String, Object> response = new HashMap<>();
        response.put("demande", demandeDetails);
        response.put("typeDemande", assignationService.getTypeDemande(demandeId));
        response.put("peutFaireSynthese", assignation.getPeutFaireSynthese());
        response.put("accesTousDocuments", assignation.getAccesTousDocuments());

        // Si accès sélectif, filtrer les documents et retourner la liste des IDs
        // autorisés
        if (!assignation.getAccesTousDocuments()) {
            // Récupérer les IDs des documents autorisés
            Set<UUID> docsAutorises = assignation.getDocumentsAutorises().stream()
                    .map(ad -> ad.getDocumentAgrement().getId())
                    .collect(Collectors.toSet());
            response.put("documentsAutorises", new ArrayList<>(docsAutorises));

            // Filtrer les documents dans la réponse pour ne garder que les autorisés
            if (demandeDetails.containsKey("documents")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> allDocs = (List<Map<String, Object>>) demandeDetails.get("documents");
                List<Map<String, Object>> filteredDocs = allDocs.stream()
                        .filter(doc -> docsAutorises.contains(UUID.fromString((String) doc.get("id"))))
                        .collect(Collectors.toList());
                demandeDetails.put("documents", filteredDocs);
            }
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Ajouter un commentaire à un dossier
     * POST /api/v1/cotems/mes-dossiers/{demandeId}/commentaires
     */
    // @PostMapping("/{demandeId}/commentaires")
    // public ResponseEntity<CommentaireResponse> ajouterCommentaire(
    //         @PathVariable UUID demandeId,
    //         @Valid @RequestBody CommentaireRequest request,
    //         @RequestHeader("Authorization") String token) {

    //     UUID userId = jwtTokenProvider.getUserIdFromToken(token.replace("Bearer ", ""));
    //     CommentaireResponse commentaire = commentaireService.ajouterCommentaire(demandeId, request, userId);

    //     return ResponseEntity.ok(commentaire);
    // }

    /**
     * Modifier un commentaire
     * PUT /api/v1/cotems/mes-dossiers/commentaires/{commentaireId}
     */
    // @PutMapping("/commentaires/{commentaireId}")
    // public ResponseEntity<CommentaireResponse> modifierCommentaire(
    //         @PathVariable UUID commentaireId,
    //         @Valid @RequestBody CommentaireRequest request,
    //         @RequestHeader("Authorization") String token) {

    //     UUID userId = jwtTokenProvider.getUserIdFromToken(token.replace("Bearer ", ""));
    //     CommentaireResponse commentaire = commentaireService.modifierCommentaire(commentaireId, request, userId);

    //     return ResponseEntity.ok(commentaire);
    // }

    /**
     * Supprimer un commentaire
     * DELETE /api/v1/cotems/mes-dossiers/commentaires/{commentaireId}
     */
    // @DeleteMapping("/commentaires/{commentaireId}")
    // public ResponseEntity<Void> supprimerCommentaire(
    //         @PathVariable UUID commentaireId,
    //         @RequestHeader("Authorization") String token) {

    //     UUID userId = jwtTokenProvider.getUserIdFromToken(token.replace("Bearer ", ""));
    //     commentaireService.supprimerCommentaire(commentaireId, userId);

    //     return ResponseEntity.noContent().build();
    // }

    /**
     * Lister les commentaires d'un dossier
     * GET /api/v1/cotems/mes-dossiers/{demandeId}/commentaires
     */
    // @GetMapping("/{demandeId}/commentaires")
    // @PreAuthorize("hasAnyRole('ADMIN_DGPS', 'UTILISATEUR_COTEMS', 'VALIDATEUR_AGREMENT')")
    // public ResponseEntity<List<CommentaireResponse>> listerCommentaires(
    //         @PathVariable UUID demandeId,
    //         @RequestHeader("Authorization") String token) {

    //     UUID userId = jwtTokenProvider.getUserIdFromToken(token.replace("Bearer ", ""));
    //     List<CommentaireResponse> commentaires = commentaireService.listerCommentaires(demandeId, userId);

    //     return ResponseEntity.ok(commentaires);
    // }

    /**
     * Créer ou modifier la synthèse d'un dossier
     * POST /api/v1/cotems/mes-dossiers/{demandeId}/synthese
     */
    // @PostMapping("/{demandeId}/synthese")
    // @PreAuthorize("hasAnyRole('ADMIN_DGPS', 'UTILISATEUR_COTEMS', 'VALIDATEUR_AGREMENT')")
    // public ResponseEntity<CommentaireResponse> creerOuModifierSynthese(
    //         @PathVariable UUID demandeId,
    //         @Valid @RequestBody CommentaireRequest request,
    //         @RequestHeader("Authorization") String token) {

    //     UUID userId = jwtTokenProvider.getUserIdFromToken(token.replace("Bearer ", ""));
    //     CommentaireResponse synthese = commentaireService.creerOuModifierSynthese(demandeId, request, userId);

    //     return ResponseEntity.ok(synthese);
    // }

    /**
     * Récupérer la synthèse d'un dossier
     * GET /api/v1/cotems/mes-dossiers/{demandeId}/synthese
     * Retourne 200 OK avec la synthèse ou null si elle n'existe pas encore
     */
    // @GetMapping("/{demandeId}/synthese")
    // @PreAuthorize("hasAnyRole('ADMIN_DGPS', 'UTILISATEUR_COTEMS', 'VALIDATEUR_AGREMENT')")
    // public ResponseEntity<CommentaireResponse> getSynthese(
    //         @PathVariable UUID demandeId,
    //         @RequestHeader("Authorization") String token) {

    //     UUID userId = jwtTokenProvider.getUserIdFromToken(token.replace("Bearer ", ""));
    //     Optional<CommentaireResponse> synthese = commentaireService.getSynthese(demandeId, userId);

    //     // Retourner 200 OK avec la synthèse ou null (au lieu de 404)
    //     return ResponseEntity.ok(synthese.orElse(null));
    // }

    /**
     * Approuver une demande (réservé à l'utilisateur qui peut faire la synthèse)
     * Fonctionne pour les mutuelles, fédérations et unions
     * POST /api/v1/cotems/mes-dossiers/{demandeId}/approuver
     */
    @PostMapping("/{demandeId}/approuver")
    public ResponseEntity<Map<String, Object>> approuverDemande(
            @PathVariable UUID demandeId,
            @Valid @RequestBody ApprouverDemandeRequest request,
            @RequestHeader("Authorization") String token) {

        UUID userId = jwtTokenProvider.getUserIdFromToken(token.replace("Bearer ", ""));

        // Vérifier que l'utilisateur peut faire la synthèse
        if (!assignationService.utilisateurPeutFaireSynthese(userId, demandeId)) {
            return ResponseEntity.status(403).build();
        }

        // Approuver la demande de manière polymorphe (fonctionne pour tous les types)
        Map<String, Object> demandeApprouvee = assignationService.approuverDemandePolymorphe(demandeId, userId,
                request);

        return ResponseEntity.ok(demandeApprouvee);
    }

    /**
     * Rejeter une demande (réservé à l'utilisateur qui peut faire la synthèse)
     * Fonctionne pour les mutuelles, fédérations et unions
     * POST /api/v1/cotems/mes-dossiers/{demandeId}/rejeter
     */
    @PostMapping("/{demandeId}/rejeter")
    public ResponseEntity<Map<String, Object>> rejeterDemande(
            @PathVariable UUID demandeId,
            @Valid @RequestBody RejeterDemandeRequest request,
            @RequestHeader("Authorization") String token) {

        UUID userId = jwtTokenProvider.getUserIdFromToken(token.replace("Bearer ", ""));

        // Vérifier que l'utilisateur peut faire la synthèse
        if (!assignationService.utilisateurPeutFaireSynthese(userId, demandeId)) {
            return ResponseEntity.status(403).build();
        }

        // Rejeter la demande de manière polymorphe (fonctionne pour tous les types)
        Map<String, Object> demandeRejetee = assignationService.rejeterDemandePolymorphe(demandeId, userId, request);

        return ResponseEntity.ok(demandeRejetee);
    }

    /**
     * Visualiser un document autorisé (inline - pour iframe/embed)
     * GET /api/v1/cotems/mes-dossiers/{demandeId}/documents/{documentId}/visualiser
     */
    @GetMapping("/{demandeId}/documents/{documentId}/visualiser")
    public ResponseEntity<Resource> visualiserDocument(
            @PathVariable UUID demandeId,
            @PathVariable UUID documentId,
            @RequestHeader("Authorization") String token) {

        try {
            UUID userId = jwtTokenProvider.getUserIdFromToken(token.replace("Bearer ", ""));

            // Vérifier que l'utilisateur a accès à ce document
            if (!assignationService.utilisateurAAccesAuDocument(userId, demandeId, documentId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            // Récupérer le document
            String cheminFichier = demandeAgrementService.getDocumentPathById(documentId);
            DocumentAgrement document = demandeAgrementService.getDocumentById(documentId);

            Path filePath = Paths.get(cheminFichier);
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            // Déterminer le type MIME
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            // Retourner le fichier avec inline (affichage dans navigateur)
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + document.getNomFichier() + "\"")
                    .body(resource);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Télécharger un document autorisé (attachment - force le téléchargement)
     * GET
     * /api/v1/cotems/mes-dossiers/{demandeId}/documents/{documentId}/telecharger
     */
    @GetMapping("/{demandeId}/documents/{documentId}/telecharger")
    public ResponseEntity<Resource> telechargerDocument(
            @PathVariable UUID demandeId,
            @PathVariable UUID documentId,
            @RequestHeader("Authorization") String token) {

        try {
            UUID userId = jwtTokenProvider.getUserIdFromToken(token.replace("Bearer ", ""));

            // Vérifier que l'utilisateur a accès à ce document
            if (!assignationService.utilisateurAAccesAuDocument(userId, demandeId, documentId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            // Récupérer le document
            String cheminFichier = demandeAgrementService.getDocumentPathById(documentId);
            DocumentAgrement document = demandeAgrementService.getDocumentById(documentId);

            Path filePath = Paths.get(cheminFichier);
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            // Déterminer le type MIME
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            // Retourner le fichier avec attachment (force le téléchargement)
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + document.getNomFichier() + "\"")
                    .body(resource);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
