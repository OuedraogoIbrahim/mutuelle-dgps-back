package com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Service;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Utilitaire pour récupérer l'utilisateur authentifié depuis le SecurityContext
 */
@Component
public class AuthenticationHelper {

    /**
     * Récupère l'utilisateur actuellement authentifié
     * 
     * @return L'utilisateur connecté
     * @throws ResourceNotFoundException si aucun utilisateur n'est authentifié
     */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResourceNotFoundException("Aucun utilisateur authentifié");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof User) {
            return (User) principal;
        }

        throw new ResourceNotFoundException("Utilisateur non trouvé dans le contexte de sécurité");
    }

    /**
     * Récupère l'ID de l'utilisateur actuellement authentifié
     * 
     * @return L'UUID de l'utilisateur connecté
     */
    public UUID getCurrentUserId() {
        return getCurrentUser().getId();
    }

    /**
     * Récupère l'ID de la mutuelle de l'utilisateur connecté
     * 
     * @return L'UUID de la mutuelle, ou null si l'utilisateur n'est pas lié à une
     *         mutuelle
     */
    public UUID getCurrentUserMutuelleId() {
        User user = getCurrentUser();
        return user.getMutuelleId();
    }

    /**
     * Récupère l'ID de la mutuelle de l'utilisateur connecté avec validation
     * Utilisé pour les endpoints réservés aux mutuelles uniquement
     * 
     * @return L'UUID de la mutuelle
     * @throws ResourceNotFoundException si l'utilisateur n'est pas lié à une
     *                                   mutuelle
     */
    public UUID requireMutuelleId() {
        User user = getCurrentUser();
        UUID mutuelleId = user.getMutuelleId();

        if (mutuelleId == null) {
            throw new ResourceNotFoundException(
                    "Accès refusé : cet endpoint est réservé aux utilisateurs liés à une mutuelle. " +
                            "Votre rôle (" + (user.getRole() != null ? user.getRole().getNom() : "non défini") +
                            ") ne permet pas d'accéder à cette ressource.");
        }

        return mutuelleId;
    }

    /**
     * Vérifie si l'utilisateur connecté est lié à une mutuelle
     * 
     * @return true si l'utilisateur a un mutuelleId non null
     */
    public boolean isMutuelleUser() {
        return getCurrentUserMutuelleId() != null;
    }

    /**
     * Récupère l'ID du centre de santé de l'utilisateur connecté
     * 
     * @return L'UUID du centre de santé, ou null si l'utilisateur n'est pas lié à
     *         un centre
     */
    public UUID getCurrentUserCentreSanteId() {
        User user = getCurrentUser();
        return user.getCentreSanteId();
    }

    /**
     * Récupère l'ID du centre de santé avec validation
     * Utilisé pour les endpoints réservés aux centres de santé uniquement
     * 
     * @return L'UUID du centre de santé
     * @throws ResourceNotFoundException si l'utilisateur n'est pas lié à un centre
     */
    public UUID requireCentreSanteId() {
        User user = getCurrentUser();
        UUID centreSanteId = user.getCentreSanteId();

        if (centreSanteId == null) {
            throw new ResourceNotFoundException(
                    "Accès refusé : cet endpoint est réservé aux gestionnaires de centres de santé. " +
                            "Votre rôle (" + (user.getRole() != null ? user.getRole().getNom() : "non défini") +
                            ") ne permet pas d'accéder à cette ressource.");
        }

        return centreSanteId;
    }

    /**
     * Vérifie si l'utilisateur connecté est lié à un centre de santé
     * 
     * @return true si l'utilisateur a un centreSanteId non null
     */
    public boolean isCentreSanteUser() {
        return getCurrentUserCentreSanteId() != null;
    }

    /**
     * Vérifie que l'utilisateur connecté est un administrateur système
     * Utilisé pour les endpoints réservés aux admins système uniquement
     * 
     * @throws ResourceNotFoundException si l'utilisateur n'est pas admin système
     */
    public void requireAdminSysteme() {
        if (!isAdminSysteme()) {
            User user = getCurrentUser();
            throw new ResourceNotFoundException(
                    "Accès refusé : cette fonctionnalité est réservée aux administrateurs système. " +
                            "Votre rôle actuel : " + (user.getRole() != null ? user.getRole().getNom() : "non défini"));
        }
    }

    /**
     * Vérifie si l'utilisateur connecté est un administrateur système
     * 
     * @return true si l'utilisateur est admin système
     */
    public boolean isAdminSysteme() {
        User user = getCurrentUser();
        return user.getRole() != null && "ADMIN_SYSTEME".equals(user.getRole().getNom());
    }

    /**
     * Vérifie si l'utilisateur connecté a accès à une mutuelle spécifique
     * 
     * @param mutuelleId L'ID de la mutuelle à vérifier
     * @return true si l'utilisateur a accès (admin système ou membre de cette
     *         mutuelle)
     */
    public boolean hasAccessToMutuelle(UUID mutuelleId) {
        // Les admins système ont accès à toutes les mutuelles
        if (isAdminSysteme()) {
            return true;
        }

        // Vérifier si l'utilisateur appartient à cette mutuelle
        UUID userMutuelleId = getCurrentUserMutuelleId();
        return userMutuelleId != null && userMutuelleId.equals(mutuelleId);
    }

    /**
     * Vérifie et lance une exception si l'utilisateur n'a pas accès à la mutuelle
     * 
     * @param mutuelleId L'ID de la mutuelle à vérifier
     * @throws ResourceNotFoundException si l'utilisateur n'a pas accès
     */
    public void verifyAccessToMutuelle(UUID mutuelleId) {
        if (!hasAccessToMutuelle(mutuelleId)) {
            throw new ResourceNotFoundException(
                    "Accès refusé : vous n'avez pas les droits pour accéder aux données de cette mutuelle");
        }
    }
}
