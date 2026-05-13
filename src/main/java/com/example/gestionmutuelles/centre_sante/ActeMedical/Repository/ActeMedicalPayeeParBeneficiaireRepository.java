package com.example.gestionmutuelles.centre_sante.ActeMedical.Repository;

import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.ActeMedicalPayeeParBeneficiaire;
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
public interface ActeMedicalPayeeParBeneficiaireRepository
                extends JpaRepository<ActeMedicalPayeeParBeneficiaire, UUID> {

        /**
         * Trouve les actes médicaux payés par bénéficiaires pour une mutuelle donnée
         */
        Page<ActeMedicalPayeeParBeneficiaire> findByMutuelleId(UUID mutuelleId, Pageable pageable);

        /**
         * Trouve les actes médicaux payés par bénéficiaires pour une mutuelle
         * avec filtres optionnels (centre de santé, dates)
         */
        @Query("SELECT a FROM ActeMedicalPayeeParBeneficiaire a WHERE a.mutuelle.id = :mutuelleId " +
                        "AND (:centreSanteId IS NULL OR a.centreSante.id = :centreSanteId) " +
                        "AND (:dateDebut IS NULL OR a.dateActe >= :dateDebut) " +
                        "AND (:dateFin IS NULL OR a.dateActe <= :dateFin)")
        Page<ActeMedicalPayeeParBeneficiaire> findByMutuelleIdWithFilters(
                        @Param("mutuelleId") UUID mutuelleId,
                        @Param("centreSanteId") UUID centreSanteId,
                        @Param("dateDebut") LocalDate dateDebut,
                        @Param("dateFin") LocalDate dateFin,
                        Pageable pageable);

        /**
         * Trouve les actes médicaux payés par bénéficiaires pour une mutuelle
         * avec filtres optionnels (centre de santé, dates) - SANS PAGINATION
         */
        @Query("SELECT a FROM ActeMedicalPayeeParBeneficiaire a WHERE a.mutuelle.id = :mutuelleId " +
                        "AND (:centreSanteId IS NULL OR a.centreSante.id = :centreSanteId) " +
                        "AND (:dateDebut IS NULL OR a.dateActe >= :dateDebut) " +
                        "AND (:dateFin IS NULL OR a.dateActe <= :dateFin)")
        List<ActeMedicalPayeeParBeneficiaire> findByMutuelleIdWithoutPagination(
                        @Param("mutuelleId") UUID mutuelleId,
                        @Param("centreSanteId") UUID centreSanteId,
                        @Param("dateDebut") LocalDate dateDebut,
                        @Param("dateFin") LocalDate dateFin);

        /**
         * Trouve les actes médicaux payés par bénéficiaires pour un centre de santé
         * avec filtres optionnels (mutuelle, dates)
         */
        @Query("SELECT a FROM ActeMedicalPayeeParBeneficiaire a WHERE a.centreSante.id = :centreSanteId " +
                        "AND (:mutuelleId IS NULL OR a.mutuelle.id = :mutuelleId) " +
                        "AND (:dateDebut IS NULL OR a.dateActe >= :dateDebut) " +
                        "AND (:dateFin IS NULL OR a.dateActe <= :dateFin)")
        Page<ActeMedicalPayeeParBeneficiaire> findByCentreSanteIdWithFilters(
                        @Param("centreSanteId") UUID centreSanteId,
                        @Param("mutuelleId") UUID mutuelleId,
                        @Param("dateDebut") LocalDate dateDebut,
                        @Param("dateFin") LocalDate dateFin,
                        Pageable pageable);

        /**
         * Trouve les actes médicaux payés par bénéficiaires pour un centre de santé
         * avec filtres optionnels (mutuelle, dates) - SANS PAGINATION
         */
        @Query("SELECT a FROM ActeMedicalPayeeParBeneficiaire a WHERE a.centreSante.id = :centreSanteId " +
                        "AND (:mutuelleId IS NULL OR a.mutuelle.id = :mutuelleId) " +
                        "AND (:dateDebut IS NULL OR a.dateActe >= :dateDebut) " +
                        "AND (:dateFin IS NULL OR a.dateActe <= :dateFin)")
        List<ActeMedicalPayeeParBeneficiaire> findByCentreSanteIdWithoutPagination(
                        @Param("centreSanteId") UUID centreSanteId,
                        @Param("mutuelleId") UUID mutuelleId,
                        @Param("dateDebut") LocalDate dateDebut,
                        @Param("dateFin") LocalDate dateFin);
}
