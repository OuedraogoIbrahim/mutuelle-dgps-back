package com.example.gestionmutuelles.Mutuelle.PersonneACharge.Repository;

import com.example.gestionmutuelles.Entity.PersonneACharge;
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
public interface PersonneAChargeRepository
                extends JpaRepository<PersonneACharge, UUID>, JpaSpecificationExecutor<PersonneACharge> {

        /**
         * Récupère toutes les personnes à charge actives (non supprimées) d'une
         * mutuelle avec filtres optionnels
         * JOIN FETCH pour charger l'adhérent et la localité
         */
        @Query("SELECT p FROM PersonneACharge p " +
                        "LEFT JOIN FETCH p.adherent a " +
                        "LEFT JOIN FETCH a.localite " +
                        "LEFT JOIN FETCH p.villageLocalite " +
                        "WHERE a.localite.mutuelleId = :mutuelleId " +
                        "AND p.deletedAt IS NULL " +
                        "AND (:adherentId IS NULL OR p.adherent.id = :adherentId) " +
                        "AND (:statut IS NULL OR p.statut = :statut) " +
                        "AND (:nom IS NULL OR LOWER(p.nom) LIKE LOWER(CONCAT('%', :nom, '%'))) " +
                        "AND (:prenom IS NULL OR LOWER(p.prenom) LIKE LOWER(CONCAT('%', :prenom, '%')))")
        Page<PersonneACharge> findAllActivesByMutuelleIdWithFilters(
                        @Param("mutuelleId") UUID mutuelleId,
                        @Param("adherentId") UUID adherentId,
                        @Param("statut") String statut,
                        @Param("nom") String nom,
                        @Param("prenom") String prenom,
                        Pageable pageable);

        /**
         * Récupère une personne à charge par ID (non supprimée uniquement)
         * JOIN FETCH pour charger l'adhérent et la localité
         */
        @Query("SELECT p FROM PersonneACharge p " +
                        "LEFT JOIN FETCH p.adherent a " +
                        "LEFT JOIN FETCH a.localite " +
                        "LEFT JOIN FETCH p.villageLocalite " +
                        "WHERE p.id = :id " +
                        "AND p.deletedAt IS NULL")
        Optional<PersonneACharge> findActiveById(@Param("id") UUID id);

        /**
         * Vérifie si un matricule existe déjà
         */
        boolean existsByMatricule(String matricule);

        /**
         * Récupère une personne à charge par son matricule
         */
        Optional<PersonneACharge> findByMatricule(String matricule);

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
         * Compte le nombre de personnes à charge actives pour un adhérent
         */
        @Query("SELECT COUNT(p) FROM PersonneACharge p " +
                        "WHERE p.adherent.id = :adherentId " +
                        "AND p.deletedAt IS NULL")
        long countActivesByAdherentId(@Param("adherentId") UUID adherentId);

        /**
         * Compte les personnes à charge dont la date d'adhésion est dans une période
         * donnée
         */
        @Query("SELECT COUNT(p) FROM PersonneACharge p WHERE p.dateAdhesion BETWEEN :debut AND :fin AND p.deletedAt IS NULL")
        long countByDateAdhesionBetweenAndDeletedAtIsNull(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);

        /**
         * Compte le nombre de personnes à charge actives pour une localité
         */
        @Query("SELECT COUNT(p) FROM PersonneACharge p " +
                        "WHERE p.villageLocalite.id = :localiteId " +
                        "AND p.deletedAt IS NULL")
        long countActivesByLocaliteId(@Param("localiteId") UUID localiteId);

        /**
         * Compte toutes les personnes à charge non supprimées
         */
        long countByDeletedAtIsNull();

        /**
         * Compte les personnes à charge non supprimées d'une mutuelle
         */
        @Query("SELECT COUNT(p) FROM PersonneACharge p WHERE p.adherent.localite.mutuelleId = :mutuelleId AND p.deletedAt IS NULL")
        long countByMutuelleId(@Param("mutuelleId") UUID mutuelleId);

        /**
         * Récupère toutes les personnes à charge actives d'un adhérent (non supprimées)
         */
        @Query("SELECT p FROM PersonneACharge p " +
                        "WHERE p.adherent.id = :adherentId " +
                        "AND p.deletedAt IS NULL " +
                        "ORDER BY p.createdAt ASC")
        List<PersonneACharge> findActivesByAdherentId(@Param("adherentId") UUID adherentId);
}
