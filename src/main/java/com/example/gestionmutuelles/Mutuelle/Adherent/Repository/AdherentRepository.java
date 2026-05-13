package com.example.gestionmutuelles.Mutuelle.Adherent.Repository;

import com.example.gestionmutuelles.Entity.Adherent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AdherentRepository extends JpaRepository<Adherent, UUID>, JpaSpecificationExecutor<Adherent> {

        /**
         * Récupère tous les adhérents non supprimés d'une mutuelle
         */
        @Query("SELECT a FROM Adherent a WHERE a.localite.mutuelleId = :mutuelleId AND a.deletedAt IS NULL")
        Page<Adherent> findAllActivesByMutuelleId(@Param("mutuelleId") UUID mutuelleId, Pageable pageable);

        /**
         * Recherche des adhérents non supprimés d'une mutuelle avec filtres optionnels
         */
        @Query("SELECT a FROM Adherent a WHERE a.localite.mutuelleId = :mutuelleId AND a.deletedAt IS NULL " +
                        "AND (:matricule IS NULL OR LOWER(a.matricule) LIKE LOWER(CONCAT('%', :matricule, '%'))) " +
                        "AND (:nom IS NULL OR LOWER(a.nom) LIKE LOWER(CONCAT('%', :nom, '%'))) " +
                        "AND (:prenom IS NULL OR LOWER(a.prenom) LIKE LOWER(CONCAT('%', :prenom, '%'))) " +
                        "AND (:dateAdhesion IS NULL OR a.dateAdhesion = :dateAdhesion) " +
                        "AND (:localiteId IS NULL OR a.localite.id = :localiteId)")
        Page<Adherent> searchAdherents(@Param("mutuelleId") UUID mutuelleId,
                        @Param("matricule") String matricule,
                        @Param("nom") String nom,
                        @Param("prenom") String prenom,
                        @Param("dateAdhesion") LocalDate dateAdhesion,
                        @Param("localiteId") UUID localiteId,
                        Pageable pageable);

        /**
         * Recherche des adhérents non supprimés d'une mutuelle avec filtres optionnels
         * (SANS PAGINATION)
         * Utilisé quand on doit appliquer des filtres côté application
         */
        @Query("SELECT a FROM Adherent a WHERE a.localite.mutuelleId = :mutuelleId AND a.deletedAt IS NULL " +
                        "AND (:matricule IS NULL OR LOWER(a.matricule) LIKE LOWER(CONCAT('%', :matricule, '%'))) " +
                        "AND (:nom IS NULL OR LOWER(a.nom) LIKE LOWER(CONCAT('%', :nom, '%'))) " +
                        "AND (:prenom IS NULL OR LOWER(a.prenom) LIKE LOWER(CONCAT('%', :prenom, '%'))) " +
                        "AND (:dateAdhesion IS NULL OR a.dateAdhesion = :dateAdhesion) " +
                        "AND (:localiteId IS NULL OR a.localite.id = :localiteId)")
        java.util.List<Adherent> searchAdherentsAll(@Param("mutuelleId") UUID mutuelleId,
                        @Param("matricule") String matricule,
                        @Param("nom") String nom,
                        @Param("prenom") String prenom,
                        @Param("dateAdhesion") LocalDate dateAdhesion,
                        @Param("localiteId") UUID localiteId);

        /**
         * Récupère un adhérent non supprimé par son ID
         */
        @Query("SELECT a FROM Adherent a WHERE a.id = :id AND a.deletedAt IS NULL")
        Optional<Adherent> findActiveById(@Param("id") UUID id);

        /**
         * Vérifie si un matricule existe déjà
         */
        boolean existsByMatricule(String matricule);

        /**
         * Récupère un adhérent par son matricule
         */
        Optional<Adherent> findByMatricule(String matricule);

        /**
         * Récupère un adhérent par son matricule, nom et prenom (case insensitive)
         * Utilisé pour la connexion mobile
         */
        @Query("SELECT a FROM Adherent a WHERE LOWER(a.matricule) = LOWER(:matricule) " +
                        "AND LOWER(a.nom) = LOWER(:nom) AND LOWER(a.prenom) = LOWER(:prenom) " +
                        "AND a.deletedAt IS NULL")
        Optional<Adherent> findByMatriculeAndNomAndPrenomIgnoreCase(@Param("matricule") String matricule,
                        @Param("nom") String nom, @Param("prenom") String prenom);

        /**
         * Récupère le dernier matricule créé pour générer le suivant (global, pour
         * toutes les mutuelles)
         */
        @Query("SELECT a.matricule FROM Adherent a WHERE a.matricule LIKE :yearPrefix ORDER BY a.createdAt DESC LIMIT 1")
        Optional<String> findLastMatriculeByYear(@Param("yearPrefix") String yearPrefix);

        /**
         * Récupère le dernier matricule créé parmi les Adhérents et PersonnesACharge
         * pour générer le suivant (compteur partagé)
         */
        @Query(value = "SELECT matricule FROM (" +
                        "SELECT matricule, created_at FROM adherents " +
                        "WHERE matricule LIKE :yearPrefix " +
                        "UNION ALL " +
                        "SELECT matricule, created_at FROM personnes_a_charge " +
                        "WHERE matricule LIKE :yearPrefix" +
                        ") AS all_matricules " +
                        "ORDER BY created_at DESC LIMIT 1", nativeQuery = true)
        Optional<String> findLastMatriculeByYearShared(@Param("yearPrefix") String yearPrefix);

        /**
         * Compte les adhérents non supprimés
         */
        long countByDeletedAtIsNull();

        /**
         * Compte les adhérents créés dans une période donnée (pour statistiques
         * mensuelles)
         */
        long countByCreatedAtBetweenAndDeletedAtIsNull(LocalDateTime debut, LocalDateTime fin);

        /**
         * Compte les adhérents dont la date d'adhésion est dans une période donnée
         */
        @Query("SELECT COUNT(a) FROM Adherent a WHERE a.dateAdhesion BETWEEN :debut AND :fin AND a.deletedAt IS NULL")
        long countByDateAdhesionBetweenAndDeletedAtIsNull(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);

        /**
         * Compte les adhérents non supprimés d'une mutuelle
         */
        @Query("SELECT COUNT(a) FROM Adherent a WHERE a.localite.mutuelleId = :mutuelleId AND a.deletedAt IS NULL")
        long countByMutuelleId(@Param("mutuelleId") UUID mutuelleId);

        /**
         * Compte les NEW adhésions pour une mutuelle dans une période donnée
         */
        @Query("SELECT COUNT(a) FROM Adherent a WHERE a.localite.mutuelleId = :mutuelleId " +
                        "AND a.dateAdhesion BETWEEN :debut AND :fin AND a.deletedAt IS NULL")
        long countNewAdhesionsByMutuelleIdAndDateBetween(@Param("mutuelleId") UUID mutuelleId,
                        @Param("debut") LocalDate debut, @Param("fin") LocalDate fin);

        /**
         * Somme des montants d'adhesion pour une mutuelle entre deux dates
         */
        @Query("SELECT COALESCE(SUM(a.montantAdhesion), 0) FROM Adherent a WHERE a.localite.mutuelleId = :mutuelleId " +
                        "AND a.dateAdhesion BETWEEN :debut AND :fin AND a.deletedAt IS NULL")
        java.math.BigDecimal sumMontantAdhesionByMutuelleIdAndDateBetween(@Param("mutuelleId") UUID mutuelleId,
                        @Param("debut") LocalDate debut, @Param("fin") LocalDate fin);
}
