package com.example.gestionmutuelles.COTEMS.Service;

import com.example.gestionmutuelles.COTEMS.DTO.CommentaireRequest;
import com.example.gestionmutuelles.COTEMS.DTO.CommentaireResponse;
import com.example.gestionmutuelles.COTEMS.Repository.AssignationDossierCotemsRepository;
import com.example.gestionmutuelles.COTEMS.Repository.CommentaireDossierCotemsRepository;
import com.example.gestionmutuelles.Entity.AssignationDossierCotems;
import com.example.gestionmutuelles.Entity.CommentaireDossierCotems;
import com.example.gestionmutuelles.Entity.DemandeAgrement;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository.DemandeAgrementRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CommentaireDossierService {

    private final CommentaireDossierCotemsRepository commentaireRepository;
    private final AssignationDossierCotemsRepository assignationRepository;
    private final AssignationDossierService assignationDossierService;
    private final DemandeAgrementRepository demandeAgrementRepository;
    private final UserRepository userRepository;
    // private final EmailService emailService; // TODO: Décommenter quand prêt

    public CommentaireDossierService(
            CommentaireDossierCotemsRepository commentaireRepository,
            AssignationDossierCotemsRepository assignationRepository,
            AssignationDossierService assignationDossierService,
            DemandeAgrementRepository demandeAgrementRepository,
            UserRepository userRepository) {
        this.commentaireRepository = commentaireRepository;
        this.assignationRepository = assignationRepository;
        this.assignationDossierService = assignationDossierService;
        this.demandeAgrementRepository = demandeAgrementRepository;
        this.userRepository = userRepository;
    }

    /**
     * Ajouter un commentaire à un dossier
     */
    @Transactional
    public CommentaireResponse ajouterCommentaire(UUID demandeId, CommentaireRequest request, UUID auteurId) {
        // Vérifier que la demande existe
        DemandeAgrement demande = demandeAgrementRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalArgumentException("Demande d'agrément non trouvée"));

        // Vérifier que l'auteur existe
        User auteur = userRepository.findById(auteurId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));

        // Vérifier que l'utilisateur est assigné au dossier
        verifierAssignation(demandeId, auteurId);

        // Créer le commentaire
        CommentaireDossierCotems commentaire = new CommentaireDossierCotems();
        commentaire.setDemandeAgrement(demande);
        commentaire.setAuteur(auteur);
        commentaire.setContenu(request.getContenu());
        commentaire.setEstSynthese(false); // Les commentaires normaux ne sont pas des synthèses
        commentaire.setDateCreation(LocalDateTime.now());

        CommentaireDossierCotems saved = commentaireRepository.save(commentaire);

        // TODO: Notifier les autres utilisateurs assignés
        // emailService.notifierNouveauCommentaire(demande, auteur, saved);

        return mapToResponse(saved);
    }

    /**
     * Modifier un commentaire existant
     */
    @Transactional
    public CommentaireResponse modifierCommentaire(UUID commentaireId, CommentaireRequest request, UUID auteurId) {
        // Récupérer le commentaire
        CommentaireDossierCotems commentaire = commentaireRepository.findByIdAndNotDeleted(commentaireId)
                .orElseThrow(() -> new IllegalArgumentException("Commentaire non trouvé"));

        // Vérifier que l'utilisateur est bien l'auteur
        if (!commentaire.getAuteur().getId().equals(auteurId)) {
            throw new IllegalStateException("Vous ne pouvez modifier que vos propres commentaires");
        }

        // Modifier le contenu
        commentaire.setContenu(request.getContenu());
        commentaire.setDateModification(LocalDateTime.now());

        CommentaireDossierCotems saved = commentaireRepository.save(commentaire);

        return mapToResponse(saved);
    }

    /**
     * Supprimer un commentaire (soft delete)
     */
    @Transactional
    public void supprimerCommentaire(UUID commentaireId, UUID auteurId) {
        // Récupérer le commentaire
        CommentaireDossierCotems commentaire = commentaireRepository.findByIdAndNotDeleted(commentaireId)
                .orElseThrow(() -> new IllegalArgumentException("Commentaire non trouvé"));

        // Vérifier que l'utilisateur est bien l'auteur
        if (!commentaire.getAuteur().getId().equals(auteurId)) {
            throw new IllegalStateException("Vous ne pouvez supprimer que vos propres commentaires");
        }

        // Interdire la suppression de la synthèse
        if (commentaire.getEstSynthese()) {
            throw new IllegalStateException("La synthèse ne peut pas être supprimée, utilisez modifierSynthese");
        }

        commentaire.softDelete();
        commentaireRepository.save(commentaire);
    }

    /**
     * Lister tous les commentaires d'un dossier (sans la synthèse)
     */
    public List<CommentaireResponse> listerCommentaires(UUID demandeId, UUID userId) {
        // Vérifier l'assignation
        verifierAssignation(demandeId, userId);

        List<CommentaireDossierCotems> commentaires = commentaireRepository
                .findCommentairesNonSyntheseByDemandeAgrementId(demandeId);

        return commentaires.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Créer ou mettre à jour la synthèse
     */
    @Transactional
    public CommentaireResponse creerOuModifierSynthese(UUID demandeId, CommentaireRequest request, UUID auteurId) {
        // Vérifier que la demande existe
        DemandeAgrement demande = demandeAgrementRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalArgumentException("Demande d'agrément non trouvée"));

        // Récupérer l'auteur
        User auteur = userRepository.findById(auteurId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));

        // Si l'utilisateur a le rôle VALIDATEUR_AGREMENT, il a accès à tous les
        // dossiers
        boolean estValidateur = auteur.getRole() != null &&
                "VALIDATEUR_AGREMENT".equals(auteur.getRole().getNom());

        // Pour les non-validateurs, vérifier l'assignation et les permissions
        if (!estValidateur) {
            AssignationDossierCotems assignation = assignationDossierService.getAssignationAvecDocuments(demandeId,
                    auteurId);

            if (!assignation.getPeutFaireSynthese()) {
                throw new IllegalStateException("Vous n'avez pas la permission de faire la synthèse");
            }
        }

        // Vérifier si une synthèse existe déjà
        Optional<CommentaireDossierCotems> syntheseExistante = commentaireRepository
                .findSyntheseByDemandeAgrementId(demandeId);

        CommentaireDossierCotems synthese;

        if (syntheseExistante.isPresent()) {
            // Modifier la synthèse existante
            synthese = syntheseExistante.get();

            // Vérifier que l'utilisateur est bien l'auteur de la synthèse
            if (!synthese.getAuteur().getId().equals(auteurId)) {
                throw new IllegalStateException(
                        "La synthèse existe déjà et a été créée par " +
                                synthese.getAuteur().getPrenom() + " " + synthese.getAuteur().getNom());
            }

            synthese.setContenu(request.getContenu());
            synthese.setDateModification(LocalDateTime.now());
        } else {
            // Créer une nouvelle synthèse
            synthese = new CommentaireDossierCotems();
            synthese.setDemandeAgrement(demande);
            synthese.setAuteur(auteur);
            synthese.setContenu(request.getContenu());
            synthese.setEstSynthese(true);
            synthese.setDateCreation(LocalDateTime.now());
        }

        CommentaireDossierCotems saved = commentaireRepository.save(synthese);

        // TODO: Notifier les autres utilisateurs assignés
        // emailService.notifierSyntheseCreeeOuModifiee(demande, auteur, saved);

        return mapToResponse(saved);
    }

    /**
     * Récupérer la synthèse d'un dossier
     */
    public Optional<CommentaireResponse> getSynthese(UUID demandeId, UUID userId) {
        // Vérifier l'assignation
        verifierAssignation(demandeId, userId);

        return commentaireRepository.findSyntheseByDemandeAgrementId(demandeId)
                .map(this::mapToResponse);
    }

    /**
     * Vérifier qu'un utilisateur est assigné à un dossier
     * Exception: Les utilisateurs avec le rôle VALIDATEUR_AGREMENT ont accès à tous
     * les dossiers
     */
    private void verifierAssignation(UUID demandeId, UUID userId) {
        // Récupérer l'utilisateur
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));

        // Si l'utilisateur a le rôle VALIDATEUR_AGREMENT, il a accès à tous les
        // dossiers
        boolean estValidateur = user.getRole() != null &&
                "VALIDATEUR_AGREMENT".equals(user.getRole().getNom());

        if (estValidateur) {
            return; // Les validateurs ont accès à tous les dossiers
        }

        // Pour les autres rôles, vérifier l'assignation
        if (!assignationDossierService.utilisateurEstAsigne(userId, demandeId)) {
            throw new IllegalStateException("Vous n'êtes pas assigné à ce dossier");
        }
    }

    /**
     * Mapper CommentaireDossierCotems vers CommentaireResponse
     */
    private CommentaireResponse mapToResponse(CommentaireDossierCotems commentaire) {
        CommentaireResponse response = new CommentaireResponse();
        response.setId(commentaire.getId());
        response.setDemandeAgrementId(commentaire.getDemandeAgrement().getId());
        response.setContenu(commentaire.getContenu());
        response.setEstSynthese(commentaire.getEstSynthese());
        response.setDateCreation(commentaire.getDateCreation());
        response.setDateModification(commentaire.getDateModification());

        // Auteur
        Map<String, Object> auteurMap = new HashMap<>();
        auteurMap.put("id", commentaire.getAuteur().getId());
        auteurMap.put("email", commentaire.getAuteur().getEmail());
        auteurMap.put("nom", commentaire.getAuteur().getNom());
        auteurMap.put("prenom", commentaire.getAuteur().getPrenom());
        response.setAuteur(auteurMap);

        return response;
    }

    /**
     * Compter les commentaires d'un dossier
     */
    public long compterCommentaires(UUID demandeId) {
        return commentaireRepository.countByDemandeAgrementIdAndNotDeleted(demandeId);
    }

    /**
     * Vérifier si une synthèse existe pour un dossier
     */
    public boolean syntheseExiste(UUID demandeId) {
        return commentaireRepository.existsSyntheseByDemandeAgrementId(demandeId);
    }
}
