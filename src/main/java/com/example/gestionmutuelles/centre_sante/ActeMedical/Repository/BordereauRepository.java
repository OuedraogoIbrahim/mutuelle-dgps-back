package com.example.gestionmutuelles.centre_sante.ActeMedical.Repository;

import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.Bordereau;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutBordereau;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BordereauRepository extends JpaRepository<Bordereau, UUID> {

        /**
         * Trouve tous les bordereaux d'un centre de santé
         */
        Page<Bordereau> findByCentreSanteId(UUID centreSanteId, Pageable pageable);

        /**
         * Trouve les bordereaux d'un centre avec filtres
         */
        @Query("SELECT b FROM Bordereau b WHERE b.centreSante.id = :centreSanteId " +
                        "AND (:mutuelleId IS NULL OR b.mutuelle.id = :mutuelleId) " +
                        "AND (:statut IS NULL OR b.statut = :statut) " +
                        "AND (:dateDebut IS NULL OR b.dateDebut >= :dateDebut) " +
                        "AND (:dateFin IS NULL OR b.dateFin <= :dateFin)")
        Page<Bordereau> findByCentreSanteIdWithFilters(
                        @Param("centreSanteId") UUID centreSanteId,
                        @Param("mutuelleId") UUID mutuelleId,
                        @Param("statut") StatutBordereau statut,
                        @Param("dateDebut") LocalDate dateDebut,
                        @Param("dateFin") LocalDate dateFin,
                        Pageable pageable);

        /**
         * Trouve un bordereau par ID et centre de santé
         */
        Optional<Bordereau> findByIdAndCentreSanteId(UUID id, UUID centreSanteId);

        /**
         * Vérifie si un bordereau existe déjà pour cette mutuelle avec des dates qui se
         * chevauchent (en excluant les bordereaux rejetés)
         */
        @Query("SELECT b FROM Bordereau b WHERE b.centreSante.id = :centreSanteId " +
                        "AND b.mutuelle.id = :mutuelleId " +
                        "AND b.statut != 'REJETE' " +
                        "AND ((b.dateDebut <= :dateFin AND b.dateFin >= :dateDebut))")
        List<Bordereau> findChevauchement(
                        @Param("centreSanteId") UUID centreSanteId,
                        @Param("mutuelleId") UUID mutuelleId,
                        @Param("dateDebut") LocalDate dateDebut,
                        @Param("dateFin") LocalDate dateFin);

        /**
         * Compte le nombre de bordereaux pour générer la référence
         */
        @Query("SELECT COUNT(b) FROM Bordereau b WHERE b.centreSante.id = :centreSanteId " +
                        "AND YEAR(b.createdAt) = :annee")
        Long countByCentreSanteIdAndAnnee(
                        @Param("centreSanteId") UUID centreSanteId,
                        @Param("annee") int annee);

        /**
         * Trouve les bordereaux d'une mutuelle avec filtres
         * Exclut automatiquement les bordereaux BROUILLON (privés au centre de santé)
         */
        @Query("SELECT b FROM Bordereau b WHERE b.mutuelle.id = :mutuelleId " +
                        "AND b.statut != 'BROUILLON' " +
                        "AND (:centreSanteId IS NULL OR b.centreSante.id = :centreSanteId) " +
                        "AND (:statut IS NULL OR b.statut = :statut) " +
                        "AND (:dateDebut IS NULL OR b.dateDebut >= :dateDebut) " +
                        "AND (:dateFin IS NULL OR b.dateFin <= :dateFin)")
        Page<Bordereau> findByMutuelleIdWithFilters(
                        @Param("mutuelleId") UUID mutuelleId,
                        @Param("centreSanteId") UUID centreSanteId,
                        @Param("statut") StatutBordereau statut,
                        @Param("dateDebut") LocalDate dateDebut,
                        @Param("dateFin") LocalDate dateFin,
                        Pageable pageable);

        /**
         * Trouve un bordereau par ID et mutuelle
         */
        Optional<Bordereau> findByIdAndMutuelleId(UUID id, UUID mutuelleId);

        /**
         * Compte le nombre de bordereaux pour une mutuelle
         */
        long countByMutuelleId(UUID mutuelleId);
}
