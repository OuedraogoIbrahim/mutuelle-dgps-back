package com.example.gestionmutuelles.Mutuelle.Convention.Repository;

import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Entity.Convention;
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
public interface ConventionRepository extends JpaRepository<Convention, UUID>, JpaSpecificationExecutor<Convention> {

        /**
         * Récupère toutes les conventions d'une mutuelle (non supprimées)
         */
        Page<Convention> findByMutuelleIdAndDeletedAtIsNull(UUID mutuelleId, Pageable pageable);

        /**
         * Récupère une convention par ID et mutuelle (non supprimée)
         */
        Optional<Convention> findByIdAndMutuelleIdAndDeletedAtIsNull(UUID id, UUID mutuelleId);

        /**
         * Récupère les conventions actives d'une mutuelle
         */
        List<Convention> findByMutuelleIdAndEstActifTrueAndDeletedAtIsNull(
                        UUID mutuelleId);

        /**
         * Récupère une convention par référence (non supprimée)
         */
        Optional<Convention> findByReferenceAndDeletedAtIsNull(String reference);

        /**
         * Vérifie si une convention existe pour une mutuelle avec cette référence
         */
        boolean existsByReferenceAndMutuelleIdAndDeletedAtIsNull(String reference, UUID mutuelleId);

        /**
         * Compte le nombre de conventions d'une mutuelle (non supprimées)
         */
        long countByMutuelleIdAndDeletedAtIsNull(UUID mutuelleId);

        /**
         * Récupère les conventions d'une mutuelle pour un centre de santé spécifique
         */
        Page<Convention> findByMutuelleIdAndDeletedAtIsNullAndIdIn(UUID mutuelleId, List<UUID> conventionIds,
                        Pageable pageable);

        /**
         * Trouve les conventions actives pour des centres de santé spécifiques
         * Une convention est active si elle n'est pas supprimée et que estActif = true
         */
        @Query("SELECT DISTINCT c FROM Convention c " +
                        "JOIN ConventionCentreSante ccs ON ccs.convention.id = c.id " +
                        "WHERE c.mutuelle.id = :mutuelleId " +
                        "AND ccs.centreSante.id IN :centresSanteIds " +
                        "AND c.estActif = true " +
                        "AND c.deletedAt IS NULL")
        List<Convention> findConventionsActivesByCentresSante(
                        @Param("mutuelleId") UUID mutuelleId,
                        @Param("centresSanteIds") List<UUID> centresSanteIds);

        /**
         * Trouve une convention active entre une mutuelle et un centre de santé
         */
        @Query("SELECT c FROM Convention c " +
                        "JOIN ConventionCentreSante ccs ON ccs.convention.id = c.id " +
                        "WHERE c.mutuelle.id = :mutuelleId " +
                        "AND ccs.centreSante.id = :centreSanteId " +
                        "AND c.estActif = true " +
                        "AND c.deletedAt IS NULL")
        Optional<Convention> findConventionActiveByMutuelleAndCentre(
                        @Param("mutuelleId") UUID mutuelleId,
                        @Param("centreSanteId") UUID centreSanteId);

        /**
         * Trouve toutes les conventions actives pour un centre de santé
         * Retourne les conventions avec leurs mutuelles distinctes
         */
        @Query("SELECT DISTINCT c FROM Convention c " +
                        "JOIN FETCH c.mutuelle " +
                        "JOIN ConventionCentreSante ccs ON ccs.convention.id = c.id " +
                        "WHERE ccs.centreSante.id = :centreSanteId " +
                        "AND c.estActif = true " +
                        "AND c.deletedAt IS NULL")
        Page<Convention> findConventionsActivesByCentreSante(
                        @Param("centreSanteId") UUID centreSanteId,
                        Pageable pageable);

        /**
         * Trouve les centres de santé ayant une convention active avec une mutuelle
         */
        @Query("SELECT DISTINCT ccs.centreSante FROM ConventionCentreSante ccs " +
                        "JOIN ccs.convention c " +
                        "WHERE c.mutuelle.id = :mutuelleId " +
                        "AND c.estActif = true " +
                        "AND c.deletedAt IS NULL")
        Page<CentreSante> findConventionsActivesByMutuelle(
                        @Param("mutuelleId") UUID mutuelleId,
                        Pageable pageable);

        /**
         * Compte le nombre de centres de santé conventionnés pour une mutuelle
         */
        @Query("SELECT COUNT(DISTINCT ccs.centreSante.id) FROM ConventionCentreSante ccs " +
                        "JOIN ccs.convention c " +
                        "WHERE c.mutuelle.id = :mutuelleId " +
                        "AND c.deletedAt IS NULL")
        long countDistinctCentresSanteByMutuelleId(@Param("mutuelleId") UUID mutuelleId);

        /**
         * Récupère les conventions filtrées par référence, centre de santé et taux
         */
        @Query("SELECT c FROM Convention c WHERE " +
                        "c.mutuelle.id = :mutuelleId " +
                        "AND c.deletedAt IS NULL " +
                        "AND (:reference IS NULL OR LOWER(c.reference) LIKE LOWER(CONCAT('%', :reference, '%'))) " +
                        "AND (:dateDebut IS NULL OR c.dateDebut >= :dateDebut) " +
                        "AND (:conventionIds IS NULL OR c.id IN :conventionIds) " +
                        "AND (:taux IS NULL OR c.tauxCouverture <= :taux)")
        Page<Convention> findByFilters(
                        @Param("mutuelleId") UUID mutuelleId,
                        @Param("reference") String reference,
                        @Param("dateDebut") LocalDate dateDebut,
                        @Param("conventionIds") List<UUID> conventionIds,
                        @Param("taux") Double taux,
                        Pageable pageable);
}