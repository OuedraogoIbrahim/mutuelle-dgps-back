package com.example.gestionmutuelles.Union.Convention.Repository;

import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Entity.ConventionUnion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConventionUnionRepository
                extends JpaRepository<ConventionUnion, UUID>, JpaSpecificationExecutor<ConventionUnion> {

        /**
         * Récupère toutes les conventions d'une union (non supprimées)
         */
        Page<ConventionUnion> findByUnionIdAndDeletedAtIsNull(UUID unionId, Pageable pageable);

        /**
         * Récupère une convention par ID et union (non supprimée)
         */
        Optional<ConventionUnion> findByIdAndUnionIdAndDeletedAtIsNull(UUID id, UUID unionId);

        /**
         * Récupère les conventions actives d'une union
         */
        List<ConventionUnion> findByUnionIdAndEstActifTrueAndDeletedAtIsNull(
                        UUID unionId);

        /**
         * Récupère une convention par référence (non supprimée)
         */
        Optional<ConventionUnion> findByReferenceAndDeletedAtIsNull(String reference);

        /**
         * Vérifie si une convention existe pour une union avec cette référence
         */
        boolean existsByReferenceAndUnionIdAndDeletedAtIsNull(String reference, UUID unionId);

        /**
         * Compte le nombre de conventions d'une union (non supprimées)
         */
        long countByUnionIdAndDeletedAtIsNull(UUID unionId);

        /**
         * Récupère les conventions d'une union pour un centre de santé spécifique
         */
        Page<ConventionUnion> findByUnionIdAndDeletedAtIsNullAndIdIn(UUID unionId, List<UUID> conventionIds,
                        Pageable pageable);

        /**
         * Trouve les conventions actives pour des centres de santé spécifiques
         * Une convention est active si elle n'est pas supprimée et que estActif = true
         */
        @Query("SELECT DISTINCT c FROM ConventionUnion c " +
                        "JOIN ConventionUnionCentreSante cucs ON cucs.conventionUnion.id = c.id " +
                        "WHERE c.union.id = :unionId " +
                        "AND cucs.centreSante.id IN :centresSanteIds " +
                        "AND c.estActif = true " +
                        "AND c.deletedAt IS NULL")
        List<ConventionUnion> findConventionsActivesByCentresSante(
                        @Param("unionId") UUID unionId,
                        @Param("centresSanteIds") List<UUID> centresSanteIds);

        /**
         * Trouve une convention active entre une union et un centre de santé
         */
        @Query("SELECT c FROM ConventionUnion c " +
                        "JOIN ConventionUnionCentreSante cucs ON cucs.conventionUnion.id = c.id " +
                        "WHERE c.union.id = :unionId " +
                        "AND cucs.centreSante.id = :centreSanteId " +
                        "AND c.estActif = true " +
                        "AND c.deletedAt IS NULL")
        Optional<ConventionUnion> findConventionActiveByUnionAndCentre(
                        @Param("unionId") UUID unionId,
                        @Param("centreSanteId") UUID centreSanteId);

        /**
         * Trouve toutes les conventions actives pour un centre de santé
         * Retourne les conventions avec leurs unions distinctes
         */
        @Query("SELECT DISTINCT c FROM ConventionUnion c " +
                        "JOIN FETCH c.union " +
                        "JOIN ConventionUnionCentreSante cucs ON cucs.conventionUnion.id = c.id " +
                        "WHERE cucs.centreSante.id = :centreSanteId " +
                        "AND c.estActif = true " +
                        "AND c.deletedAt IS NULL")
        Page<ConventionUnion> findConventionsActivesByCentreSante(
                        @Param("centreSanteId") UUID centreSanteId,
                        Pageable pageable);

        /**
         * Trouve les centres de santé ayant une convention active avec une union
         */
        @Query("SELECT DISTINCT cucs.centreSante FROM ConventionUnionCentreSante cucs " +
                        "JOIN cucs.conventionUnion c " +
                        "WHERE c.union.id = :unionId " +
                        "AND c.estActif = true " +
                        "AND c.deletedAt IS NULL")
        Page<CentreSante> findConventionsActivesByUnion(
                        @Param("unionId") UUID unionId,
                        Pageable pageable);

        /**
         * Compte le nombre de centres de santé conventionnés pour une union
         */
        @Query("SELECT COUNT(DISTINCT cucs.centreSante.id) FROM ConventionUnionCentreSante cucs " +
                        "JOIN cucs.conventionUnion c " +
                        "WHERE c.union.id = :unionId " +
                        "AND c.deletedAt IS NULL")
        long countDistinctCentresSanteByUnionId(@Param("unionId") UUID unionId);

        /**
         * Récupère les conventions filtrées par référence, centre de santé
         */
        @Query("SELECT c FROM ConventionUnion c WHERE " +
                        "c.union.id = :unionId " +
                        "AND c.deletedAt IS NULL " +
                        "AND (:reference IS NULL OR LOWER(c.reference) LIKE LOWER(CONCAT('%', :reference, '%'))) " +
                        "AND (:dateDebut IS NULL OR c.dateDebut >= :dateDebut) " +
                        "AND (:conventionIds IS NULL OR c.id IN :conventionIds)")
        Page<ConventionUnion> findByFilters(
                        @Param("unionId") UUID unionId,
                        @Param("reference") String reference,
                        @Param("dateDebut") LocalDate dateDebut,
                        @Param("conventionIds") List<UUID> conventionIds,
                        Pageable pageable);

        /**
         * Trouve les conventions actives pour des fédérations spécifiques
         * Une convention est active si elle n'est pas supprimée et que estActif = true
         */
        @Query("SELECT DISTINCT c FROM ConventionUnion c " +
                        "JOIN ConventionUnionFederation cuf ON cuf.conventionUnion.id = c.id " +
                        "WHERE c.union.id = :unionId " +
                        "AND cuf.federation.id IN :federationIds " +
                        "AND c.estActif = true " +
                        "AND c.deletedAt IS NULL")
        List<ConventionUnion> findConventionsActivesByFederations(
                        @Param("unionId") UUID unionId,
                        @Param("federationIds") List<UUID> federationIds);
}
