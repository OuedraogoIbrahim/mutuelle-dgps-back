package com.example.gestionmutuelles.centre_sante.ActeMedical.Repository;

import com.example.gestionmutuelles.Entity.ActeMedicalInterMutualite;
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
public interface ActeMedicalInterMutualiteRepository extends JpaRepository<ActeMedicalInterMutualite, UUID> {

    /**
     * Récupère les actes inter-mutuelles par bénéficiaire
     */
    List<ActeMedicalInterMutualite> findByBeneficiaireId(UUID beneficiaireId);

    /**
     * Récupère les actes inter-mutuelles par mutuelle bénéficiaire
     */
    Page<ActeMedicalInterMutualite> findByMutuelleBeneficiaireId(UUID mutuelleId, Pageable pageable);

    /**
     * Récupère les actes inter-mutuelles par mutuelle prestataire
     */
    Page<ActeMedicalInterMutualite> findByMutuellePrestataireId(UUID mutuelleId, Pageable pageable);

    /**
     * Récupère les actes avec un statut donné pour une mutuelle bénéficiaire
     */
    List<ActeMedicalInterMutualite> findByMutuelleBeneficiaireIdAndStatut(UUID mutuelleId,
            StatutActeMedical statut);

    /**
     * Récupère les actes inter-mutuelles pour une période donnée
     */
    @Query("SELECT a FROM ActeMedicalInterMutualite a WHERE a.mutuelleBeneficiaire.id = :mutuelleId AND a.dateActe BETWEEN :dateDebut AND :dateFin")
    List<ActeMedicalInterMutualite> findByMutuelleBeneficiaireIdAndDateRange(
            @Param("mutuelleId") UUID mutuelleId,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin);

    /**
     * Récupère les actes inter-mutuelles pour un centre de santé
     */
    List<ActeMedicalInterMutualite> findByCentreSanteId(UUID centreSanteId);

    /**
     * Récupère les actes inter-mutuelles avec filtres avancés pour un centre de
     * santé
     */
    @Query("SELECT DISTINCT a FROM ActeMedicalInterMutualite a " +
            "JOIN FETCH a.mutuelleBeneficiaire " +
            "JOIN FETCH a.mutuellePrestataire " +
            "JOIN FETCH a.centreSante " +
            "LEFT JOIN FETCH a.convention " +
            "WHERE a.centreSante.id = :centreSanteId " +
            "AND (:mutuelleBeneficiaireId IS NULL OR a.mutuelleBeneficiaire.id = :mutuelleBeneficiaireId) " +
            "AND (:mutuellePrestaireId IS NULL OR a.mutuellePrestataire.id = :mutuellePrestaireId) " +
            "AND (:statut IS NULL OR a.statut = :statut) " +
            "AND (:dateDebut IS NULL OR a.dateActe >= :dateDebut) " +
            "AND (:dateFin IS NULL OR a.dateActe <= :dateFin)")
    Page<ActeMedicalInterMutualite> findByCentreSanteIdWithFilters(
            @Param("centreSanteId") UUID centreSanteId,
            @Param("mutuelleBeneficiaireId") UUID mutuelleBeneficiaireId,
            @Param("mutuellePrestaireId") UUID mutuellePrestaireId,
            @Param("statut") StatutActeMedical statut,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin,
            Pageable pageable);

    /**
     * Récupère les actes inter-mutuelles avec filtres avancés pour une mutuelle
     * bénéficiaire
     */
    @Query("SELECT DISTINCT a FROM ActeMedicalInterMutualite a " +
            "JOIN FETCH a.mutuelleBeneficiaire " +
            "JOIN FETCH a.mutuellePrestataire " +
            "JOIN FETCH a.centreSante " +
            "LEFT JOIN FETCH a.convention " +
            "WHERE a.mutuelleBeneficiaire.id = :mutuelleBeneficiaireId " +
            "AND (:mutuellePrestaireId IS NULL OR a.mutuellePrestataire.id = :mutuellePrestaireId) " +
            "AND (:centreSanteId IS NULL OR a.centreSante.id = :centreSanteId) " +
            "AND (:statut IS NULL OR a.statut = :statut) " +
            "AND (:dateDebut IS NULL OR a.dateActe >= :dateDebut) " +
            "AND (:dateFin IS NULL OR a.dateActe <= :dateFin)")
    Page<ActeMedicalInterMutualite> findByMutuelleBeneficiaireIdWithFilters(
            @Param("mutuelleBeneficiaireId") UUID mutuelleBeneficiaireId,
            @Param("mutuellePrestaireId") UUID mutuellePrestaireId,
            @Param("centreSanteId") UUID centreSanteId,
            @Param("statut") StatutActeMedical statut,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin,
            Pageable pageable);

    /**
     * DISTINCT a FROM ActeMedicalInterMutualite a " +
     * "JOIN FETCH a.mutuelleBeneficiaire " +
     * "JOIN FETCH a.mutuellePrestataire " +
     * "JOIN FETCH a.centreSante " +
     * "LEFT JOIN FETCH a.convention " +
     * "WHERE re les actes inter-mutuelles avec filtres avancés pour une mutuelle
     * prestataire
     */
    @Query("SELECT a FROM ActeMedicalInterMutualite a WHERE " +
            "a.mutuellePrestataire.id = :mutuellePrestaireId " +
            "AND (:mutuelleBeneficiaireId IS NULL OR a.mutuelleBeneficiaire.id = :mutuelleBeneficiaireId) " +
            "AND (:centreSanteId IS NULL OR a.centreSante.id = :centreSanteId) " +
            "AND (:statut IS NULL OR a.statut = :statut) " +
            "AND (:dateDebut IS NULL OR a.dateActe >= :dateDebut) " +
            "AND (:dateFin IS NULL OR a.dateActe <= :dateFin)")
    Page<ActeMedicalInterMutualite> findByMutuellePrestaireIdWithFilters(
            @Param("mutuellePrestaireId") UUID mutuellePrestaireId,
            @Param("mutuelleBeneficiaireId") UUID mutuelleBeneficiaireId,
            @Param("centreSanteId") UUID centreSanteId,
            @Param("statut") StatutActeMedical statut,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin,
            Pageable pageable);

    /**
     * Récupère les actes inter-mutuelles d'une mutuelle prestataire avec un statut
     * donné pour une période
     */
    @Query("SELECT a FROM ActeMedicalInterMutualite a WHERE " +
            "a.mutuellePrestataire.id = :mutuellePrestaireId " +
            "AND a.statut = :statut " +
            "AND a.dateActe >= :dateDebut " +
            "AND a.dateActe <= :dateFin")
    List<ActeMedicalInterMutualite> findByMutuellePrestaireIdAndStatut(
            @Param("mutuellePrestaireId") UUID mutuellePrestaireId,
            @Param("statut") StatutActeMedical statut,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin);

    /**
     * Récupère un acte inter-mutuelle par ID avec toutes les relations chargées
     */
    @Query("SELECT DISTINCT a FROM ActeMedicalInterMutualite a " +
            "JOIN FETCH a.mutuelleBeneficiaire " +
            "JOIN FETCH a.mutuellePrestataire " +
            "JOIN FETCH a.centreSante " +
            "LEFT JOIN FETCH a.convention " +
            "LEFT JOIN FETCH a.lignes " +
            "WHERE a.id = :id")
    java.util.Optional<ActeMedicalInterMutualite> findByIdWithDetails(@Param("id") UUID id);
}
