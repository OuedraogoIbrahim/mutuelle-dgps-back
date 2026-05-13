package com.example.gestionmutuelles.Mutuelle.Comptabilite.Repository;

import com.example.gestionmutuelles.Entity.Operation;
import com.example.gestionmutuelles.Enum.SensOperation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Repository pour la gestion des opérations (journal)
 */
@Repository
public interface OperationRepository extends JpaRepository<Operation, UUID> {

    /**
     * Récupérer toutes les opérations d'une mutuelle
     */
    List<Operation> findByMutuelleIdOrderByDateOperationDesc(UUID mutuelleId);

    /**
     * Récupérer les opérations d'une mutuelle avec pagination
     */
    Page<Operation> findByMutuelleIdOrderByDateOperationDesc(UUID mutuelleId, Pageable pageable);

    /**
     * Récupérer les opérations d'une mutuelle entre deux dates
     */
    List<Operation> findByMutuelleIdAndDateOperationBetweenOrderByDateOperationDesc(
            UUID mutuelleId, LocalDate dateDebut, LocalDate dateFin);

    /**
     * Récupérer les opérations d'une mutuelle d'un sens particulier
     */
    List<Operation> findByMutuelleIdAndSensOrderByDateOperationDesc(UUID mutuelleId, SensOperation sens);

    /**
     * Récupérer les opérations d'une mutuelle d'une nature particulière
     */
    List<Operation> findByMutuelleIdAndNatureIdOrderByDateOperationDesc(UUID mutuelleId, Long natureId);

    /**
     * Récupérer une opération par son code comptable
     */
    Operation findByCodeComptable(String codeComptable);

    /**
     * Vérifier si un code comptable existe
     */
    boolean existsByCodeComptable(String codeComptable);

    /**
     * Récupérer les opérations avec filtres avancés (dateDebut, dateFin, sens,
     * libelle) et pagination
     */
    @Query("SELECT o FROM Operation o " +
            "WHERE o.mutuelleId = :mutuelleId " +
            "AND (:dateDebut IS NULL OR o.dateOperation >= :dateDebut) " +
            "AND (:dateFin IS NULL OR o.dateOperation <= :dateFin) " +
            "AND (:sens IS NULL OR o.sens = :sens) " +
            "AND (:libelle IS NULL OR LOWER(o.libelle) LIKE LOWER(CONCAT('%', :libelle, '%'))) " +
            "ORDER BY o.dateOperation DESC")
    Page<Operation> findWithFilters(
            @Param("mutuelleId") UUID mutuelleId,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin,
            @Param("sens") SensOperation sens,
            @Param("libelle") String libelle,
            Pageable pageable);

    /**
     * Calculer le total des recettes d'une mutuelle
     */
    @Query("SELECT COALESCE(SUM(o.montant), 0) FROM Operation o " +
            "WHERE o.mutuelleId = :mutuelleId AND o.sens = 'RECETTE'")
    BigDecimal calculateTotalRecettes(@Param("mutuelleId") UUID mutuelleId);

    /**
     * Calculer le total des dépenses d'une mutuelle
     */
    @Query("SELECT COALESCE(SUM(o.montant), 0) FROM Operation o " +
            "WHERE o.mutuelleId = :mutuelleId AND o.sens = 'DEPENSE'")
    BigDecimal calculateTotalDepenses(@Param("mutuelleId") UUID mutuelleId);

    /**
     * Calculer le total des recettes entre deux dates
     */
    @Query("SELECT COALESCE(SUM(o.montant), 0) FROM Operation o " +
            "WHERE o.mutuelleId = :mutuelleId AND o.sens = 'RECETTE' " +
            "AND o.dateOperation BETWEEN :dateDebut AND :dateFin")
    BigDecimal calculateTotalRecettesBetween(@Param("mutuelleId") UUID mutuelleId,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin);

    /**
     * Calculer le total des dépenses entre deux dates
     */
    @Query("SELECT COALESCE(SUM(o.montant), 0) FROM Operation o " +
            "WHERE o.mutuelleId = :mutuelleId AND o.sens = 'DEPENSE' " +
            "AND o.dateOperation BETWEEN :dateDebut AND :dateFin")
    BigDecimal calculateTotalDepensesBetween(@Param("mutuelleId") UUID mutuelleId,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin);
}
