package com.example.gestionmutuelles.COTEMS.Repository;

import com.example.gestionmutuelles.Entity.AssignationDossierUnion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssignationDossierUnionRepository extends JpaRepository<AssignationDossierUnion, UUID> {

    /**
     * Trouver toutes les assignations actives d'une union (non supprimées)
     */
    @Query("SELECT a FROM AssignationDossierUnion a " +
            "WHERE a.demandeAgrement.id = :demandeId " +
            "AND a.deletedAt IS NULL " +
            "ORDER BY a.dateAssignation DESC")
    List<AssignationDossierUnion> findByDemandeAgrementIdAndNotDeleted(@Param("demandeId") UUID demandeId);

    /**
     * Trouver toutes les assignations d'un utilisateur COTEMS (non supprimées)
     */
    @Query("SELECT a FROM AssignationDossierUnion a " +
            "LEFT JOIN FETCH a.demandeAgrement " +
            "LEFT JOIN FETCH a.assignePar " +
            "WHERE a.utilisateurCotems.id = :userId " +
            "AND a.deletedAt IS NULL " +
            "ORDER BY a.dateAssignation DESC")
    List<AssignationDossierUnion> findByUtilisateurCotemsIdAndNotDeleted(@Param("userId") UUID userId);

    /**
     * Trouver toutes les assignations d'un utilisateur COTEMS avec pagination (non
     * supprimées)
     */
    @Query("SELECT a FROM AssignationDossierUnion a " +
            "LEFT JOIN FETCH a.demandeAgrement " +
            "LEFT JOIN FETCH a.assignePar " +
            "WHERE a.utilisateurCotems.id = :userId " +
            "AND a.deletedAt IS NULL")
    Page<AssignationDossierUnion> findByUtilisateurCotemsIdAndNotDeletedPaginated(
            @Param("userId") UUID userId,
            Pageable pageable);

    /**
     * Trouver les assignations d'un utilisateur avec filtres optionnels (nom et
     * statut)
     */
    @Query("SELECT a FROM AssignationDossierUnion a " +
            "LEFT JOIN FETCH a.demandeAgrement d " +
            "LEFT JOIN FETCH a.assignePar " +
            "WHERE a.utilisateurCotems.id = :userId " +
            "AND a.deletedAt IS NULL " +
            "AND (:nom IS NULL OR LOWER(d.intitule) LIKE LOWER(CONCAT('%', :nom, '%'))) " +
            "AND (:statut IS NULL OR d.demandeStatut = :statut)")
    Page<AssignationDossierUnion> findByUserIdAndFilters(
            @Param("userId") UUID userId,
            @Param("nom") String nom,
            @Param("statut") com.example.gestionmutuelles.Enum.StatutDemandeAgrement statut,
            Pageable pageable);

    /**
     * Trouver une assignation spécifique non supprimée
     */
    @Query("SELECT a FROM AssignationDossierUnion a " +
            "LEFT JOIN FETCH a.demandeAgrement " +
            "LEFT JOIN FETCH a.utilisateurCotems " +
            "LEFT JOIN FETCH a.assignePar " +
            "WHERE a.id = :assignationId " +
            "AND a.deletedAt IS NULL")
    Optional<AssignationDossierUnion> findByIdAndNotDeleted(@Param("assignationId") UUID assignationId);

    /**
     * Vérifier si un utilisateur est assigné à un dossier (non supprimé)
     */
    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END " +
            "FROM AssignationDossierUnion a " +
            "WHERE a.demandeAgrement.id = :demandeId " +
            "AND a.utilisateurCotems.id = :userId " +
            "AND a.deletedAt IS NULL")
    boolean existsByDemandeAgrementIdAndUtilisateurCotemsIdAndNotDeleted(
            @Param("demandeId") UUID demandeId,
            @Param("userId") UUID userId);

    /**
     * Trouver l'utilisateur qui peut faire la synthèse pour un dossier
     */
    @Query("SELECT a FROM AssignationDossierUnion a " +
            "WHERE a.demandeAgrement.id = :demandeId " +
            "AND a.peutFaireSynthese = true " +
            "AND a.deletedAt IS NULL")
    Optional<AssignationDossierUnion> findByDemandeAgrementIdAndPeutFaireSynthese(
            @Param("demandeId") UUID demandeId);

    /**
     * Compter le nombre d'assignations actives pour un dossier
     */
    @Query("SELECT COUNT(a) FROM AssignationDossierUnion a " +
            "WHERE a.demandeAgrement.id = :demandeId " +
            "AND a.deletedAt IS NULL")
    long countByDemandeAgrementIdAndNotDeleted(@Param("demandeId") UUID demandeId);
}
