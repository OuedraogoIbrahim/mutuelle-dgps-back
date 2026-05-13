package com.example.gestionmutuelles.centre_sante.ActeMedical.Repository;

import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.ActeMedical;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutActeMedical;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface ActeMedicalRepository extends JpaRepository<ActeMedical, UUID> {

        /**
         * Trouve tous les actes médicaux pour un bénéficiaire donné (adhérent ou
         * personne à charge)
         */
        @Query("SELECT a FROM ActeMedical a WHERE a.adherent.id = :beneficiaireId OR a.personneACharge.id = :beneficiaireId")
        Page<ActeMedical> findByBeneficiaireId(@Param("beneficiaireId") UUID beneficiaireId, Pageable pageable);

        /**
         * Trouve tous les actes médicaux pour un centre de santé donné
         */
        Page<ActeMedical> findByCentreSanteId(UUID centreSanteId, Pageable pageable);

        /**
         * Trouve tous les actes médicaux pour une mutuelle donnée
         */
        Page<ActeMedical> findByMutuelleId(UUID mutuelleId, Pageable pageable);

        /**
         * Trouve tous les actes médicaux par statut
         */
        Page<ActeMedical> findByStatut(StatutActeMedical statut, Pageable pageable);

        /**
         * Trouve les actes médicaux entre deux dates
         */
        @Query("SELECT a FROM ActeMedical a WHERE a.dateActe BETWEEN :dateDebut AND :dateFin")
        Page<ActeMedical> findByDateActeBetween(
                        @Param("dateDebut") LocalDate dateDebut,
                        @Param("dateFin") LocalDate dateFin,
                        Pageable pageable);

        /**
         * Trouve les actes médicaux d'un centre de santé entre deux dates
         */
        @Query("SELECT a FROM ActeMedical a WHERE a.centreSante.id = :centreSanteId " +
                        "AND a.dateActe BETWEEN :dateDebut AND :dateFin")
        Page<ActeMedical> findByCentreSanteIdAndDateActeBetween(
                        @Param("centreSanteId") UUID centreSanteId,
                        @Param("dateDebut") LocalDate dateDebut,
                        @Param("dateFin") LocalDate dateFin,
                        Pageable pageable);

        /**
         * Trouve les actes médicaux d'un bénéficiaire entre deux dates
         */
        @Query("SELECT a FROM ActeMedical a WHERE (a.adherent.id = :beneficiaireId OR a.personneACharge.id = :beneficiaireId) "
                        +
                        "AND a.dateActe BETWEEN :dateDebut AND :dateFin")
        List<ActeMedical> findByBeneficiaireIdAndDateActeBetween(
                        @Param("beneficiaireId") UUID beneficiaireId,
                        @Param("dateDebut") LocalDate dateDebut,
                        @Param("dateFin") LocalDate dateFin);

        /**
         * Trouve les actes médicaux d'un centre de santé par statut
         */
        Page<ActeMedical> findByCentreSanteIdAndStatut(
                        UUID centreSanteId,
                        StatutActeMedical statut,
                        Pageable pageable);

        /**
         * Trouve les actes médicaux d'un centre avec filtres optionnels
         */
        @Query("SELECT a FROM ActeMedical a WHERE a.centreSante.id = :centreSanteId " +
                        "AND (:mutuelleId IS NULL OR a.mutuelle.id = :mutuelleId) " +
                        "AND (:statut IS NULL OR a.statut = :statut) " +
                        "AND (:dateDebut IS NULL OR a.dateActe >= :dateDebut) " +
                        "AND (:dateFin IS NULL OR a.dateActe <= :dateFin)")
        Page<ActeMedical> findByCentreSanteIdWithFilters(
                        @Param("centreSanteId") UUID centreSanteId,
                        @Param("mutuelleId") UUID mutuelleId,
                        @Param("statut") StatutActeMedical statut,
                        @Param("dateDebut") LocalDate dateDebut,
                        @Param("dateFin") LocalDate dateFin,
                        Pageable pageable);

        /**
         * Trouve les actes médicaux pour générer un bordereau
         */
        @Query("SELECT a FROM ActeMedical a " +
                        "WHERE a.centreSante.id = :centreSanteId " +
                        "AND a.mutuelle.id = :mutuelleId " +
                        "AND a.statut = :statut " +
                        "AND a.dateActe BETWEEN :dateDebut AND :dateFin")
        List<ActeMedical> findActesForBordereau(
                        @Param("centreSanteId") UUID centreSanteId,
                        @Param("mutuelleId") UUID mutuelleId,
                        @Param("statut") StatutActeMedical statut,
                        @Param("dateDebut") LocalDate dateDebut,
                        @Param("dateFin") LocalDate dateFin);

        /**
         * Trouve les actes médicaux d'une mutuelle avec filtres optionnels
         */
        @Query("SELECT a FROM ActeMedical a WHERE a.mutuelle.id = :mutuelleId " +
                        "AND (:centreSanteId IS NULL OR a.centreSante.id = :centreSanteId) " +
                        "AND (:statut IS NULL OR a.statut = :statut) " +
                        "AND (:dateDebut IS NULL OR a.dateActe >= :dateDebut) " +
                        "AND (:dateFin IS NULL OR a.dateActe <= :dateFin)")
        Page<ActeMedical> findByMutuelleIdWithFilters(
                        @Param("mutuelleId") UUID mutuelleId,
                        @Param("centreSanteId") UUID centreSanteId,
                        @Param("statut") StatutActeMedical statut,
                        @Param("dateDebut") LocalDate dateDebut,
                        @Param("dateFin") LocalDate dateFin,
                        Pageable pageable);

        /**
         * Trouve toutes les mutuelles distinctes ayant des actes EN_ATTENTE
         * pour un centre de santé sur une période donnée
         */
        @Query("SELECT DISTINCT a.mutuelle FROM ActeMedical a " +
                        "WHERE a.centreSante.id = :centreSanteId " +
                        "AND a.statut = :statut " +
                        "AND a.dateActe BETWEEN :dateDebut AND :dateFin")
        List<com.example.gestionmutuelles.Entity.Mutuelle> findDistinctMutuellesWithActes(
                        @Param("centreSanteId") UUID centreSanteId,
                        @Param("statut") StatutActeMedical statut,
                        @Param("dateDebut") LocalDate dateDebut,
                        @Param("dateFin") LocalDate dateFin);

        /**
         * Trouve tous les centres de santé distincts ayant des actes EN_ATTENTE
         * pour une mutuelle sur une période donnée
         */
        @Query("SELECT DISTINCT a.centreSante FROM ActeMedical a " +
                        "WHERE a.mutuelle.id = :mutuelleId " +
                        "AND a.statut = :statut " +
                        "AND a.dateActe BETWEEN :dateDebut AND :dateFin")
        List<com.example.gestionmutuelles.Entity.CentreSante> findDistinctCentresWithActes(
                        @Param("mutuelleId") UUID mutuelleId,
                        @Param("statut") StatutActeMedical statut,
                        @Param("dateDebut") LocalDate dateDebut,
                        @Param("dateFin") LocalDate dateFin);

        /**
         * Compte le nombre d'actes médicaux pour une mutuelle
         */
        long countByMutuelleId(UUID mutuelleId);

        /**
         * Calcule la somme des montants des actes pour une mutuelle
         */
        @Query("SELECT COALESCE(SUM(a.montantTotal), 0) FROM ActeMedical a WHERE a.mutuelle.id = :mutuelleId")
        java.math.BigDecimal sumMontantByMutuelleId(@Param("mutuelleId") UUID mutuelleId);
}
