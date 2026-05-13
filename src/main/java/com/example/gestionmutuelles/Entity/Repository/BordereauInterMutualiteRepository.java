package com.example.gestionmutuelles.Entity.Repository;

import com.example.gestionmutuelles.Entity.BordereauInterMutualite;
import com.example.gestionmutuelles.Enum.StatutBordereauInterMutualite;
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
public interface BordereauInterMutualiteRepository extends JpaRepository<BordereauInterMutualite, UUID> {

    /**
     * Trouve les bordereaux créés par la mutuelle prestataire (créancière)
     */
    @Query("SELECT b FROM BordereauInterMutualite b WHERE b.mutuelleCreanciere.id = :mutuelleId ORDER BY b.dateCreation DESC")
    Page<BordereauInterMutualite> findByMutuelleCreanciere(
            @Param("mutuelleId") UUID mutuelleId,
            Pageable pageable);

    /**
     * Trouve les bordereaux reçus par la mutuelle bénéficiaire (débitrice)
     */
    @Query("SELECT b FROM BordereauInterMutualite b WHERE b.mutuelleDébitrice.id = :mutuelleId ORDER BY b.dateCreation DESC")
    Page<BordereauInterMutualite> findByMutuelleDébitrice(
            @Param("mutuelleId") UUID mutuelleId,
            Pageable pageable);

    /**
     * Finds les bordereaux non rejetés pour une période donnée (pour vérifier les
     * chevauchements)
     */
    @Query("SELECT b FROM BordereauInterMutualite b " +
            "WHERE b.mutuelleCreanciere.id = :mutuelleCreanciere " +
            "AND b.mutuelleDébitrice.id = :mutuelleDébitrice " +
            "AND b.dateDebut <= :dateFin " +
            "AND b.dateFin >= :dateDebut " +
            "AND b.statut != 'REJETE'")
    List<BordereauInterMutualite> findChevauchement(
            @Param("mutuelleCreanciere") UUID mutuelleCreanciere,
            @Param("mutuelleDébitrice") UUID mutuelleDébitrice,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin);

    /**
     * Finds les bordereaux avec filtres optionnels (pour le prestataire)
     */
    @Query("SELECT b FROM BordereauInterMutualite b " +
            "WHERE b.mutuelleCreanciere.id = :mutuelleId " +
            "AND (:statut IS NULL OR b.statut = :statut) " +
            "AND (:mutuelleDébitrice IS NULL OR b.mutuelleDébitrice.id = :mutuelleDébitrice) " +
            "AND (:dateDebut IS NULL OR b.dateCreation >= :dateDebut) " +
            "AND (:dateFin IS NULL OR b.dateCreation <= :dateFin) " +
            "ORDER BY b.dateCreation DESC")
    Page<BordereauInterMutualite> findByMutuelleCreanciere(
            @Param("mutuelleId") UUID mutuelleId,
            @Param("statut") StatutBordereauInterMutualite statut,
            @Param("mutuelleDébitrice") UUID mutuelleDébitrice,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin,
            Pageable pageable);

    /**
     * Finds les bordereaux avec filtres optionnels (pour le bénéficiaire)
     */
    @Query("SELECT b FROM BordereauInterMutualite b " +
            "WHERE b.mutuelleDébitrice.id = :mutuelleId " +
            "AND (:statut IS NULL OR b.statut = :statut) " +
            "AND (:mutuelleCreanciere IS NULL OR b.mutuelleCreanciere.id = :mutuelleCreanciere) " +
            "AND (:dateDebut IS NULL OR b.dateCreation >= :dateDebut) " +
            "AND (:dateFin IS NULL OR b.dateCreation <= :dateFin) " +
            "ORDER BY b.dateCreation DESC")
    Page<BordereauInterMutualite> findByMutuelleDébitrice(
            @Param("mutuelleId") UUID mutuelleId,
            @Param("statut") StatutBordereauInterMutualite statut,
            @Param("mutuelleCreanciere") UUID mutuelleCreanciere,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin,
            Pageable pageable);

    /**
     * Génère une référence unique pour le bordereau
     */
    @Query(value = "SELECT COUNT(b) FROM BordereauInterMutualite b WHERE b.mutuelleCreanciere.id = :mutuelleId")
    long countByMutuelleCreanciere(@Param("mutuelleId") UUID mutuelleId);
}
