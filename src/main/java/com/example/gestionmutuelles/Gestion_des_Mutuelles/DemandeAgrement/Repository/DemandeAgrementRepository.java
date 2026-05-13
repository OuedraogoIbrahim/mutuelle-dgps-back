package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository;

import com.example.gestionmutuelles.Entity.DemandeAgrement;
import com.example.gestionmutuelles.Enum.StatutDemandeAgrement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DemandeAgrementRepository extends JpaRepository<DemandeAgrement, UUID> {

        /**
         * Vérifie si une demande avec ce code existe déjà
         */
        boolean existsByCode(String code);

        /**
         * Trouve une demande par son code
         */
        Optional<DemandeAgrement> findByCode(String code);

        /**
         * Liste toutes les demandes par statut
         */
        Page<DemandeAgrement> findByStatut(StatutDemandeAgrement statut, Pageable pageable);

        /**
         * Liste toutes les demandes par statut (sans pagination)
         */
        List<DemandeAgrement> findByStatut(StatutDemandeAgrement statut);

        /**
         * Vérifie si un numéro d'immatriculation existe déjà
         */
        boolean existsByNumeroImmatriculation(String numeroImmatriculation);

        /**
         * Trouve une demande par son numéro d'immatriculation
         */
        Optional<DemandeAgrement> findByNumeroImmatriculation(String numeroImmatriculation);

        /**
         * Liste toutes les demandes par email de contact
         */
        List<DemandeAgrement> findByEmailContactOrderByCreatedAtDesc(String emailContact);

        /**
         * Compte le nombre de demandes en attente
         */
        @Query("SELECT COUNT(d) FROM DemandeAgrement d WHERE d.statut = 'EN_ATTENTE'")
        long countDemandesEnAttente();

        /**
         * Compte le nombre de demandes par statut
         */
        long countByStatut(StatutDemandeAgrement statut);

        /**
         * Liste les demandes soumises entre deux dates
         */
        @Query("SELECT d FROM DemandeAgrement d WHERE d.dateSoumission BETWEEN :dateDebut AND :dateFin ORDER BY d.dateSoumission DESC")
        List<DemandeAgrement> findDemandesParPeriode(
                        @Param("dateDebut") Instant dateDebut,
                        @Param("dateFin") Instant dateFin);

        /**
         * Recherche par nom ou code
         */
        @Query("SELECT d FROM DemandeAgrement d WHERE " +
                        "LOWER(d.nom) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                        "LOWER(d.code) LIKE LOWER(CONCAT('%', :search, '%'))")
        Page<DemandeAgrement> searchByNomOrCode(@Param("search") String search, Pageable pageable);

        /**
         * Recherche combinée avec filtres optionnels (nom et statut)
         */
        @Query("SELECT d FROM DemandeAgrement d WHERE " +
                        "(:nom IS NULL OR LOWER(d.nom) LIKE LOWER(CONCAT('%', :nom, '%'))) AND " +
                        "(:statut IS NULL OR d.statut = :statut)")
        Page<DemandeAgrement> findByFilters(
                        @Param("nom") String nom,
                        @Param("statut") StatutDemandeAgrement statut,
                        Pageable pageable);

        /**
         * Liste les demandes par région
         */
        @Query("SELECT d FROM DemandeAgrement d WHERE d.region.id = :regionId ORDER BY d.dateSoumission DESC")
        List<DemandeAgrement> findByRegionId(@Param("regionId") UUID regionId);

        /**
         * Trouve les demandes d'une mutuelle par statuts (via mutuelleCreee)
         */
        @Query("SELECT d FROM DemandeAgrement d WHERE d.mutuelleCreee.id = :mutuelleId AND d.statut IN :statuts")
        List<DemandeAgrement> findByMutuelleCreeeIdAndStatutIn(@Param("mutuelleId") UUID mutuelleId,
                        @Param("statuts") List<StatutDemandeAgrement> statuts);

        /**
         * Trouve la dernière demande d'une mutuelle (via mutuelleCreee)
         */
        @Query("SELECT d FROM DemandeAgrement d WHERE d.mutuelleCreee.id = :mutuelleId ORDER BY d.createdAt DESC")
        Optional<DemandeAgrement> findFirstByMutuelleCreeeIdOrderByCreatedAtDesc(@Param("mutuelleId") UUID mutuelleId);
}
