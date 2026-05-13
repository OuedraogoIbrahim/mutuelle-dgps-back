package com.example.gestionmutuelles.COTEMS.Repository;

import com.example.gestionmutuelles.Entity.CommentaireDossierCotems;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CommentaireDossierCotemsRepository extends JpaRepository<CommentaireDossierCotems, UUID> {

    /**
     * Trouver tous les commentaires non supprimés d'un dossier
     */
    @Query("SELECT c FROM CommentaireDossierCotems c " +
            "LEFT JOIN FETCH c.auteur " +
            "WHERE c.demandeAgrement.id = :demandeId " +
            "AND c.deletedAt IS NULL " +
            "ORDER BY c.dateCreation DESC")
    List<CommentaireDossierCotems> findByDemandeAgrementIdAndNotDeleted(@Param("demandeId") UUID demandeId);

    /**
     * Trouver tous les commentaires standards (non synthèse) d'un dossier
     */
    @Query("SELECT c FROM CommentaireDossierCotems c " +
            "LEFT JOIN FETCH c.auteur " +
            "WHERE c.demandeAgrement.id = :demandeId " +
            "AND c.estSynthese = false " +
            "AND c.deletedAt IS NULL " +
            "ORDER BY c.dateCreation DESC")
    List<CommentaireDossierCotems> findCommentairesNonSyntheseByDemandeAgrementId(@Param("demandeId") UUID demandeId);

    /**
     * Trouver la synthèse d'un dossier (si elle existe)
     */
    @Query("SELECT c FROM CommentaireDossierCotems c " +
            "LEFT JOIN FETCH c.auteur " +
            "WHERE c.demandeAgrement.id = :demandeId " +
            "AND c.estSynthese = true " +
            "AND c.deletedAt IS NULL")
    Optional<CommentaireDossierCotems> findSyntheseByDemandeAgrementId(@Param("demandeId") UUID demandeId);

    /**
     * Vérifier si une synthèse existe déjà pour un dossier
     */
    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END " +
            "FROM CommentaireDossierCotems c " +
            "WHERE c.demandeAgrement.id = :demandeId " +
            "AND c.estSynthese = true " +
            "AND c.deletedAt IS NULL")
    boolean existsSyntheseByDemandeAgrementId(@Param("demandeId") UUID demandeId);

    /**
     * Trouver un commentaire par ID (non supprimé)
     */
    @Query("SELECT c FROM CommentaireDossierCotems c " +
            "LEFT JOIN FETCH c.auteur " +
            "LEFT JOIN FETCH c.demandeAgrement " +
            "WHERE c.id = :commentaireId " +
            "AND c.deletedAt IS NULL")
    Optional<CommentaireDossierCotems> findByIdAndNotDeleted(@Param("commentaireId") UUID commentaireId);

    /**
     * Compter le nombre de commentaires d'un dossier
     */
    @Query("SELECT COUNT(c) FROM CommentaireDossierCotems c " +
            "WHERE c.demandeAgrement.id = :demandeId " +
            "AND c.deletedAt IS NULL")
    long countByDemandeAgrementIdAndNotDeleted(@Param("demandeId") UUID demandeId);
}
