package com.example.gestionmutuelles.COTEMS.Repository;

import com.example.gestionmutuelles.Entity.AssignationDossierFederation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssignationDossierFederationRepository extends JpaRepository<AssignationDossierFederation, UUID> {

    /**
     * Trouver toutes les assignations actives d'une fédération (non supprimées)
     */
    @Query("SELECT a FROM AssignationDossierFederation a " +
            "WHERE a.demandeAgrement.id = :demandeId " +
            "AND a.deletedAt IS NULL " +
            "ORDER BY a.dateAssignation DESC")
    List<AssignationDossierFederation> findByDemandeAgrementIdAndNotDeleted(@Param("demandeId") UUID demandeId);

    /**
     * Trouver toutes les assignations d'un utilisateur COTEMS (non supprimées)
     */
    @Query("SELECT a FROM AssignationDossierFederation a " +
            "LEFT JOIN FETCH a.demandeAgrement " +
            "LEFT JOIN FETCH a.assignePar " +
            "WHERE a.utilisateurCotems.id = :userId " +
            "AND a.deletedAt IS NULL " +
            "ORDER BY a.dateAssignation DESC")
    List<AssignationDossierFederation> findByUtilisateurCotemsIdAndNotDeleted(@Param("userId") UUID userId);

    /**
     * Trouver toutes les assignations d'un utilisateur COTEMS avec pagination (non
     * supprimées)
     */
    @Query("SELECT a FROM AssignationDossierFederation a " +
            "LEFT JOIN FETCH a.demandeAgrement " +
            "LEFT JOIN FETCH a.assignePar " +
            "WHERE a.utilisateurCotems.id = :userId " +
            "AND a.deletedAt IS NULL")
    Page<AssignationDossierFederation> findByUtilisateurCotemsIdAndNotDeletedPaginated(
            @Param("userId") UUID userId,
            Pageable pageable);

    /**
     * Trouver les assignations d'un utilisateur avec filtres optionnels (nom et
     * statut)
     */
    @Query("SELECT a FROM AssignationDossierFederation a " +
            "LEFT JOIN FETCH a.demandeAgrement d " +
            "LEFT JOIN FETCH a.assignePar " +
            "WHERE a.utilisateurCotems.id = :userId " +
            "AND a.deletedAt IS NULL " +
            "AND (:nom IS NULL OR LOWER(d.nom) LIKE LOWER(CONCAT('%', :nom, '%'))) " +
            "AND (:statut IS NULL OR d.statut = :statut)")
    Page<AssignationDossierFederation> findByUserIdAndFilters(
            @Param("userId") UUID userId,
            @Param("nom") String nom,
            @Param("statut") com.example.gestionmutuelles.Enum.StatutDemandeAgrement statut,
            Pageable pageable);

    /**
     * Trouver une assignation spécifique non supprimée
     */
    @Query("SELECT a FROM AssignationDossierFederation a " +
            "LEFT JOIN FETCH a.demandeAgrement " +
            "LEFT JOIN FETCH a.utilisateurCotems " +
            "LEFT JOIN FETCH a.assignePar " +
            "WHERE a.id = :assignationId " +
            "AND a.deletedAt IS NULL")
    Optional<AssignationDossierFederation> findByIdAndNotDeleted(@Param("assignationId") UUID assignationId);

    /**
     * Vérifier si un utilisateur est assigné à un dossier (non supprimé)
     */
    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END " +
            "FROM AssignationDossierFederation a " +
            "WHERE a.demandeAgrement.id = :demandeId " +
            "AND a.utilisateurCotems.id = :userId " +
            "AND a.deletedAt IS NULL")
    boolean existsByDemandeAgrementIdAndUtilisateurCotemsIdAndNotDeleted(
            @Param("demandeId") UUID demandeId,
            @Param("userId") UUID userId);

    /**
     * Trouver l'utilisateur qui peut faire la synthèse pour un dossier
     */
    @Query("SELECT a FROM AssignationDossierFederation a " +
            "WHERE a.demandeAgrement.id = :demandeId " +
            "AND a.peutFaireSynthese = true " +
            "AND a.deletedAt IS NULL")
    Optional<AssignationDossierFederation> findByDemandeAgrementIdAndPeutFaireSynthese(
            @Param("demandeId") UUID demandeId);

    /**
     * Compter le nombre d'assignations actives pour un dossier
     */
    @Query("SELECT COUNT(a) FROM AssignationDossierFederation a " +
            "WHERE a.demandeAgrement.id = :demandeId " +
            "AND a.deletedAt IS NULL")
    long countByDemandeAgrementIdAndNotDeleted(@Param("demandeId") UUID demandeId);
}
