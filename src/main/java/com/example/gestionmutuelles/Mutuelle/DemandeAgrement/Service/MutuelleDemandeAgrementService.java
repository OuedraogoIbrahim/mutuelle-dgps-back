package com.example.gestionmutuelles.Mutuelle.DemandeAgrement.Service;

import com.example.gestionmutuelles.Entity.DemandeAgrement;
import com.example.gestionmutuelles.Entity.DocumentAgrement;
import com.example.gestionmutuelles.Entity.MembreBureau;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Enum.DomaineActivite;
import com.example.gestionmutuelles.Enum.StatutDemandeAgrement;
import com.example.gestionmutuelles.Enum.StatutMutuelle;
import com.example.gestionmutuelles.Enum.TypeDocumentAgrement;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.DemandeAgrementResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository.DemandeAgrementRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository.DocumentAgrementRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository.MembreBureauRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Mutuelle.DemandeAgrement.Exception.ValidationDemandeAgrementException;
import com.example.gestionmutuelles.Mutuelle.DemandeAgrement.DTO.MutuelleDemandeAgrementCreateRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Service pour la gestion des demandes d'agrément côté mutuelle
 */
@Service
public class MutuelleDemandeAgrementService {

    private final DemandeAgrementRepository demandeAgrementRepository;
    private final DocumentAgrementRepository documentAgrementRepository;
    private final MembreBureauRepository membreBureauRepository;
    private final MutuelleRepository mutuelleRepository;

    @Value("${app.upload.dir:uploads/agrement}")
    private String uploadDir;

    @Value("${app.base-url:localhost:8080}")
    private String baseUrl;

    public MutuelleDemandeAgrementService(
            DemandeAgrementRepository demandeAgrementRepository,
            DocumentAgrementRepository documentAgrementRepository,
            MembreBureauRepository membreBureauRepository,
            MutuelleRepository mutuelleRepository) {
        this.demandeAgrementRepository = demandeAgrementRepository;
        this.documentAgrementRepository = documentAgrementRepository;
        this.membreBureauRepository = membreBureauRepository;
        this.mutuelleRepository = mutuelleRepository;
    }

    /**
     * Génère un code unique pour la demande d'agrément
     * Format: DA-{timestamp}-{randomPart} (ex: DA-1712707800047-A3F2B)
     * 
     * Utilise un timestamp + UUID pour éviter les race conditions
     * et garantir l'unicité même en cas de requêtes concurrentes
     */
    private String genererCodeUnique() {
        String code;
        int tentatives = 0;
        int maxTentatives = 5;

        do {
            long timestamp = System.currentTimeMillis();
            String randomPart = UUID.randomUUID().toString().substring(0, 5).toUpperCase();
            code = String.format("DA-%d-%s", timestamp, randomPart);
            tentatives++;
        } while (demandeAgrementRepository.existsByCode(code) && tentatives < maxTentatives);

        if (tentatives >= maxTentatives) {
            throw new IllegalStateException(
                    "Impossible de générer un code unique après " + maxTentatives + " tentatives");
        }

        return code;
    }

    /**
     * Crée une demande d'agrément pour une mutuelle connectée
     * Pré-remplit les informations depuis la mutuelle
     * 
     * Validations :
     * - La mutuelle ne doit pas être déjà agréée
     * - La mutuelle ne doit pas avoir de demande en cours
     */
    @Transactional
    public DemandeAgrementResponse creerDemandePourMutuelle(UUID mutuelleId,
            MutuelleDemandeAgrementCreateRequest request) {
        // Récupérer la mutuelle
        Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId)
                .orElseThrow(() -> new IllegalArgumentException("Mutuelle non trouvée"));

        // VALIDATION 1 : Vérifier si la mutuelle est déjà agréée via le champ estAgreee
        if (Boolean.TRUE.equals(mutuelle.getEstAgreee())) {
            throw new ValidationDemandeAgrementException(
                    "Votre mutuelle est déjà agréée. Vous ne pouvez pas soumettre une nouvelle demande d'agrément.",
                    ValidationDemandeAgrementException.Raison.MUTUELLE_ALREADY_AGREED);
        }

        // VALIDATION 2 : Vérifier s'il existe déjà une demande en cours
        // Une mutuelle peut soumettre une nouvelle demande SEULEMENT si :
        // - Aucune demande n'existe
        // - OU si la dernière demande a été rejetée (statut REJETEE)
        List<DemandeAgrement> demandesEnCours = demandeAgrementRepository
                .findByMutuelleCreeeIdAndStatutIn(
                        mutuelleId,
                        List.of(
                                StatutDemandeAgrement.EN_ATTENTE,
                                StatutDemandeAgrement.EN_COURS_EXAMEN,
                                StatutDemandeAgrement.DOCUMENTS_INCOMPLETS,
                                StatutDemandeAgrement.APPROUVEE,
                                StatutDemandeAgrement.TERMINEE));

        if (!demandesEnCours.isEmpty()) {
            DemandeAgrement demandeExistante = demandesEnCours.get(0);
            throw new ValidationDemandeAgrementException(
                    String.format(
                            "Votre mutuelle a déjà une demande d'agrément en cours (Code: %s, Statut: %s). "
                                    +
                                    "Vous devez attendre le traitement de cette demande avant d'en soumettre une nouvelle.",
                            demandeExistante.getCode(),
                            demandeExistante.getStatut().name()),
                    ValidationDemandeAgrementException.Raison.DEMANDE_ALREADY_SUBMITTED);
        }

        // Note : Si la demande précédente est REJETEE, elle n'est pas dans la liste
        // ci-dessus
        // donc la mutuelle peut créer une nouvelle demande

        // Générer un code unique
        String codeGenere = genererCodeUnique();

        // Créer la demande avec les infos de la mutuelle
        DemandeAgrement demande = new DemandeAgrement();
        demande.setCode(codeGenere);
        demande.setMutuelleCreee(mutuelle); // Utilise mutuelleCreee pour le lien

        // Pré-remplir les informations depuis la mutuelle
        demande.setNom(mutuelle.getNom());
        demande.setAbbreviation(mutuelle.getAbbreviation());
        demande.setEmailContact(mutuelle.getMail()); // Mutuelle utilise getMail()
        demande.setAdresse(mutuelle.getAdresse());
        demande.setTelephone(mutuelle.getTelephone());
        demande.setType(mutuelle.getType());
        demande.setMontantCotisation(mutuelle.getMontantCotisation());
        demande.setDureeObservationMois(mutuelle.getDureeObservationMois());
        demande.setAlerteNombreContact(mutuelle.getAlerteNombreContact());
        demande.setAlerteNombreMandatParPersonne(mutuelle.getAlerteNombreMandatParPersonne());
        demande.setAlerteDureePenaliteJours(mutuelle.getAlerteDureePenaliteJours());

        // Région - DemandeAgrement stocke directement l'entité Region
        if (mutuelle.getRegion() != null) {
            demande.setRegion(mutuelle.getRegion());
        }

        // Province
        if (mutuelle.getProvince() != null) {
            demande.setProvince(mutuelle.getProvince());
        }

        // Commune
        if (mutuelle.getCommune() != null) {
            demande.setCommune(mutuelle.getCommune());
        }

        // Union - DemandeAgrement stocke directement l'entité Union
        if (mutuelle.getUnion() != null) {
            demande.setUnion(mutuelle.getUnion());
        }

        // Structure accompagnement
        if (mutuelle.getStructureAccompagnement() != null) {
            demande.setStructureAccompagnement(mutuelle.getStructureAccompagnement());
        }

        // Article et Signature
        demande.setNumeroArticle(request.getNumeroArticle());
        demande.setDateSignature(request.getDateSignature());
        demande.setNumeroArrete(request.getNumeroArrete());

        // Statut initial
        demande.setStatut(StatutDemandeAgrement.EN_ATTENTE);

        // Sauvegarder
        DemandeAgrement savedDemande = demandeAgrementRepository.save(demande);

        return mapToResponse(savedDemande);
    }

    /**
     * Upload un document pour une demande d'agrément
     * Vérifie que la demande appartient à la mutuelle connectée
     */
    @Transactional
    public void uploaderDocument(UUID mutuelleId, UUID demandeId, TypeDocumentAgrement typeDocument,
            MultipartFile file)
            throws IOException {

        // Récupérer la demande
        DemandeAgrement demande = demandeAgrementRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalArgumentException("Demande d'agrément non trouvée"));

        // Vérifier que la demande appartient à la mutuelle connectée
        if (demande.getMutuelleCreee() == null || !demande.getMutuelleCreee().getId().equals(mutuelleId)) {
            throw new IllegalStateException(
                    "Cette demande d'agrément n'appartient pas à votre mutuelle. Accès refusé.");
        }

        // Vérifier que la demande est modifiable
        if (demande.getStatut() == StatutDemandeAgrement.APPROUVEE ||
                demande.getStatut() == StatutDemandeAgrement.REJETEE ||
                demande.getStatut() == StatutDemandeAgrement.TERMINEE) {
            throw new IllegalStateException(
                    "Cette demande ne peut plus être modifiée car elle est " + demande.getStatut().name());
        }

        // Créer le répertoire de stockage
        Path uploadPath = Paths.get(uploadDir, demandeId.toString());
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Sauvegarder le fichier
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String filename = typeDocument.name() + "_" + System.currentTimeMillis() + extension;
        Path filePath = uploadPath.resolve(filename);

        // Copier le fichier
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Vérifier si un document de ce type existe déjà
        documentAgrementRepository.findByDemandeAgrementIdAndTypeDocument(demandeId, typeDocument)
                .ifPresent(doc -> {
                    // Supprimer l'ancien fichier
                    try {
                        Files.deleteIfExists(Paths.get(doc.getCheminFichier()));
                    } catch (IOException e) {
                        // Log l'erreur mais continue
                    }
                    documentAgrementRepository.delete(doc);
                });

        // Créer le document
        DocumentAgrement document = new DocumentAgrement();
        document.setDemandeAgrement(demande);
        document.setTypeDocument(typeDocument);
        document.setNomFichier(originalFilename);
        document.setCheminFichier(filePath.toString());
        document.setTypeMime(file.getContentType());
        document.setTailleFichier(file.getSize());
        document.setEstValide(false);

        documentAgrementRepository.save(document);
    }

    /**
     * Récupère la demande d'agrément d'une mutuelle
     * Retourne la dernière demande basée sur la date de soumission
     */
    @Transactional(readOnly = true)
    public DemandeAgrementResponse getDemandeByMutuelle(UUID mutuelleId) {
        System.out.println(">>> SERVICE: Recherche demande pour mutuelle ID: " + mutuelleId);

        // Récupérer TOUTES les demandes pour déboguer
        List<DemandeAgrement> toutesLesDemandesMutuelle = demandeAgrementRepository
                .findAll()
                .stream()
                .filter(d -> d.getMutuelleCreee() != null && d.getMutuelleCreee().getId().equals(mutuelleId))
                .sorted((a, b) -> {
                    // Trier par date de soumission (DESC) si disponible, sinon par createdAt
                    if (a.getDateSoumission() != null && b.getDateSoumission() != null) {
                        return b.getDateSoumission().compareTo(a.getDateSoumission());
                    } else if (a.getDateSoumission() != null) {
                        return -1; // a a une date de soumission, a vient en premier
                    } else if (b.getDateSoumission() != null) {
                        return 1; // b a une date de soumission, b vient en premier
                    } else {
                        return b.getCreatedAt().compareTo(a.getCreatedAt());
                    }
                })
                .toList();

        System.out.println(">>> TOUTES LES DEMANDES TROUVÉES: " + toutesLesDemandesMutuelle.size());
        toutesLesDemandesMutuelle.forEach(d -> {
            System.out.println("  - ID: " + d.getId() +
                    ", Code: " + d.getCode() +
                    ", Statut: " + d.getStatut() +
                    ", DateSoumission: " + d.getDateSoumission() +
                    ", CreatedAt: " + d.getCreatedAt() +
                    ", MutuelleID: " + (d.getMutuelleCreee() != null ? d.getMutuelleCreee().getId() : "NULL"));
        });

        // Récupérer la dernière demande basée sur la date de soumission
        DemandeAgrement demande = toutesLesDemandesMutuelle.stream()
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Aucune demande d'agrément trouvée pour cette mutuelle"));

        System.out.println(">>> DEMANDE RETOURNÉE: Code=" + demande.getCode() +
                ", Statut=" + demande.getStatut() +
                ", DateSoumission=" + demande.getDateSoumission());

        return mapToResponse(demande);
    }

    /**
     * Télécharge/Prévisualise un document de la demande
     * Vérifie que la demande appartient à la mutuelle connectée
     */
    @Transactional(readOnly = true)
    public Map<String, Object> telechargerDocument(UUID mutuelleId, UUID demandeId, UUID documentId) {
        // Récupérer la demande
        DemandeAgrement demande = demandeAgrementRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalArgumentException("Demande d'agrément non trouvée"));

        // Vérifier que la demande appartient à la mutuelle connectée
        if (demande.getMutuelleCreee() == null || !demande.getMutuelleCreee().getId().equals(mutuelleId)) {
            throw new IllegalStateException(
                    "Cette demande d'agrément n'appartient pas à votre mutuelle. Accès refusé.");
        }

        // Récupérer le document
        DocumentAgrement document = documentAgrementRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document non trouvé"));

        // Vérifier que le document appartient à cette demande
        if (!document.getDemandeAgrement().getId().equals(demandeId)) {
            throw new IllegalArgumentException("Ce document n'appartient pas à cette demande");
        }

        // Charger le fichier
        try {
            Path filePath = Paths.get(document.getCheminFichier());
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new IllegalStateException("Le fichier n'existe pas ou n'est pas lisible");
            }

            Map<String, Object> result = new HashMap<>();
            result.put("resource", resource);
            result.put("nomFichier", document.getNomFichier());
            result.put("contentType", document.getTypeMime() != null ? document.getTypeMime()
                    : "application/octet-stream");

            return result;

        } catch (MalformedURLException e) {
            throw new IllegalStateException("Erreur lors du chargement du fichier: " + e.getMessage());
        }
    }

    /**
     * Mappe une entité DemandeAgrement vers un DTO DemandeAgrementResponse
     */
    private DemandeAgrementResponse mapToResponse(DemandeAgrement demande) {
        DemandeAgrementResponse response = new DemandeAgrementResponse();
        response.setId(demande.getId());
        response.setCode(demande.getCode());
        response.setNom(demande.getNom());
        response.setAbbreviation(demande.getAbbreviation());
        response.setEmailContact(demande.getEmailContact());
        response.setAdresse(demande.getAdresse());
        response.setTelephone(demande.getTelephone());
        response.setType(demande.getType());
        response.setMontantCotisation(demande.getMontantCotisation());
        response.setDureeObservationMois(demande.getDureeObservationMois());
        response.setAlerteNombreContact(demande.getAlerteNombreContact());
        response.setAlerteNombreMandatParPersonne(demande.getAlerteNombreMandatParPersonne());
        response.setAlerteDureePenaliteJours(demande.getAlerteDureePenaliteJours());
        response.setStatut(demande.getStatut());
        response.setDateSoumission(demande.getDateSoumission());
        response.setDateTraitement(demande.getDateTraitement());
        response.setDateApprobation(demande.getDateApprobation());
        response.setCommentaireAdmin(demande.getCommentaireAdmin());
        response.setMotifRejet(demande.getMotifRejet());
        response.setNumeroImmatriculation(demande.getNumeroImmatriculation());
        response.setNumeroArticle(demande.getNumeroArticle());
        response.setDateSignature(demande.getDateSignature());
        response.setNumeroArrete(demande.getNumeroArrete());
        response.setCreatedAt(demande.getCreatedAt());
        response.setUpdatedAt(demande.getUpdatedAt());

        // Région
        if (demande.getRegion() != null) {
            DemandeAgrementResponse.LocalisationInfo regionInfo = new DemandeAgrementResponse.LocalisationInfo();
            regionInfo.setId(demande.getRegion().getId());
            regionInfo.setNom(demande.getRegion().getNom());
            regionInfo.setCode(demande.getRegion().getCode());
            response.setRegion(regionInfo);
        }

        // Province
        if (demande.getProvince() != null) {
            DemandeAgrementResponse.LocalisationInfo provinceInfo = new DemandeAgrementResponse.LocalisationInfo();
            provinceInfo.setId(demande.getProvince().getId());
            provinceInfo.setNom(demande.getProvince().getNom());
            provinceInfo.setCode(demande.getProvince().getCode());
            response.setProvince(provinceInfo);
        }

        // Commune
        if (demande.getCommune() != null) {
            DemandeAgrementResponse.LocalisationInfo communeInfo = new DemandeAgrementResponse.LocalisationInfo();
            communeInfo.setId(demande.getCommune().getId());
            communeInfo.setNom(demande.getCommune().getNom());
            communeInfo.setCode(demande.getCommune().getCode());
            response.setCommune(communeInfo);
        }

        // Union
        if (demande.getUnion() != null) {
            DemandeAgrementResponse.UnionInfo unionInfo = new DemandeAgrementResponse.UnionInfo();
            unionInfo.setId(demande.getUnion().getId());
            unionInfo.setNom(demande.getUnion().getIntitule()); // Union utilise getIntitule()
            unionInfo.setCode(demande.getUnion().getCode());
            response.setUnion(unionInfo);
        }

        // Domaine d'activité
        if (demande.getDomaineActivite() != null) {
            response.setDomaineActivite(demande.getDomaineActivite());
        }

        // Structure accompagnement
        if (demande.getStructureAccompagnement() != null) {
            DemandeAgrementResponse.StructureInfo structureInfo = new DemandeAgrementResponse.StructureInfo();
            structureInfo.setId(demande.getStructureAccompagnement().getId());
            structureInfo.setNom(demande.getStructureAccompagnement().getRaisonSociale());
            response.setStructureAccompagnement(structureInfo);
        }

        // Mutuelle créée
        if (demande.getMutuelleCreee() != null) {
            response.setMutuelleCreeeId(demande.getMutuelleCreee().getId());
        }

        // Traité par
        if (demande.getTraitePar() != null) {
            DemandeAgrementResponse.UserInfo userInfo = new DemandeAgrementResponse.UserInfo();
            userInfo.setId(demande.getTraitePar().getId());
            userInfo.setNom(demande.getTraitePar().getNom());
            userInfo.setPrenom(demande.getTraitePar().getPrenom());
            response.setTraitePar(userInfo);
        }

        // Documents
        List<DocumentAgrement> documents = documentAgrementRepository
                .findByDemandeAgrementIdOrderByDateUploadAsc(demande.getId());
        List<DemandeAgrementResponse.DocumentInfo> documentInfos = new ArrayList<>();

        for (DocumentAgrement doc : documents) {
            DemandeAgrementResponse.DocumentInfo docInfo = new DemandeAgrementResponse.DocumentInfo();
            docInfo.setId(doc.getId());
            docInfo.setTypeDocument(doc.getTypeDocument().name());
            docInfo.setTypeDocumentDescription(doc.getTypeDocument().getDescription());
            docInfo.setNomFichier(doc.getNomFichier());
            docInfo.setCheminFichier(doc.getCheminFichier());
            docInfo.setTypeMime(doc.getTypeMime());
            docInfo.setTailleFichier(doc.getTailleFichier());
            docInfo.setEstValide(doc.getEstValide());
            docInfo.setCommentaireAdmin(doc.getCommentaireAdmin());
            docInfo.setDateUpload(doc.getDateUpload());
            docInfo.setDateValidation(doc.getDateValidation());

            // Utiliser l'URL complète : baseUrl + "/" + chemin du fichier
            String urlCompleteDocument = baseUrl + "/" + doc.getCheminFichier();
            docInfo.setUrlTelechargement(urlCompleteDocument);

            documentInfos.add(docInfo);
        }

        response.setDocuments(documentInfos);

        // Membres du Bureau
        List<MembreBureau> membresBureau = membreBureauRepository
                .findByDemandeAgrementIdOrderByCreatedAtAsc(demande.getId());
        List<DemandeAgrementResponse.MembreBureauInfo> membresBureauInfos = new ArrayList<>();

        for (MembreBureau membre : membresBureau) {
            DemandeAgrementResponse.MembreBureauInfo membreInfo = new DemandeAgrementResponse.MembreBureauInfo();
            membreInfo.setId(membre.getId());
            membreInfo.setNom(membre.getNom());
            membreInfo.setPrenom(membre.getPrenom());
            membreInfo.setTelephone(membre.getTelephone());
            membreInfo.setFonction(membre.getFonction());
            membreInfo.setType(membre.getType().name());
            membreInfo.setAppartientConseilAdministration(membre.getAppartientConseilAdministration());

            // Utiliser l'URL complète : baseUrl + "/" + chemin du cassier judiciaire
            String urlCompleteCassier = baseUrl + membre.getCassierJudiaireUrl();
            membreInfo.setUrlCassierJudiciaire(urlCompleteCassier);

            membresBureauInfos.add(membreInfo);
        }

        response.setMembresBureau(membresBureauInfos);

        return response;
    }
}
