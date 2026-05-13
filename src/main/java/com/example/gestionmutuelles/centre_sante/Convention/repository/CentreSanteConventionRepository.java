package com.example.gestionmutuelles.centre_sante.Convention.repository;

import com.example.gestionmutuelles.Entity.Convention;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Repository pour les conventions côté centre de santé
 */
@Repository
public interface CentreSanteConventionRepository extends JpaRepository<Convention, UUID> {

    /**
     * Récupère toutes les conventions d'un centre de santé avec filtres
     */
    @Query("""
            SELECT DISTINCT c FROM Convention c
            JOIN ConventionCentreSante ccs ON ccs.convention.id = c.id
            WHERE ccs.centreSante.id = :centreSanteId
            AND c.deletedAt IS NULL
            AND (:reference IS NULL OR LOWER(c.reference) LIKE LOWER(CONCAT('%', :reference, '%')))
            AND (:mutuelleId IS NULL OR c.mutuelle.id = :mutuelleId)
            AND (:dateDebutMin IS NULL OR c.dateDebut >= :dateDebutMin)
            AND (:dateDebutMax IS NULL OR c.dateDebut <= :dateDebutMax)
            AND (:estatActif IS NULL OR c.estActif = :estatActif)
            ORDER BY c.dateDebut DESC
            """)
    Page<Convention> findConventionsByCentreSanteWithFilters(
            @Param("centreSanteId") UUID centreSanteId,
            @Param("reference") String reference,
            @Param("mutuelleId") UUID mutuelleId,
            @Param("dateDebutMin") LocalDate dateDebutMin,
            @Param("dateDebutMax") LocalDate dateDebutMax,
            @Param("estatActif") Boolean estActif,
            Pageable pageable);

    /**
     * Compte le nombre de centres associés à une convention
     */
    @Query("SELECT COUNT(ccs) FROM ConventionCentreSante ccs WHERE ccs.convention.id = :conventionId")
    long countCentresSanteByConvention(@Param("conventionId") UUID conventionId);

    /**
     * Vérifie si une convention appartient à un centre de santé spécifique
     */
    @Query("""
            SELECT COUNT(ccs) > 0 FROM ConventionCentreSante ccs
            WHERE ccs.centreSante.id = :centreSanteId
            AND ccs.convention.id = :conventionId
            """)
    boolean existsConventionForCentreSante(@Param("centreSanteId") UUID centreSanteId,
            @Param("conventionId") UUID conventionId);

    /**
     * Trouve une convention active d'un centre de santé avec une mutuelle spécifique
     * (autre que celle en cours de modification)
     */
    @Query("""
            SELECT c FROM Convention c
            JOIN ConventionCentreSante ccs ON ccs.convention.id = c.id
            WHERE ccs.centreSante.id = :centreSanteId
            AND c.mutuelle.id = :mutuelleId
            AND c.estActif = true
            AND c.id != :conventionIdExclude
            AND c.deletedAt IS NULL
            LIMIT 1
            """)
    Convention findActiveConventionByMutuelleAndCentre(
            @Param("centreSanteId") UUID centreSanteId,
            @Param("mutuelleId") UUID mutuelleId,
            @Param("conventionIdExclude") UUID conventionIdExclude);
}
