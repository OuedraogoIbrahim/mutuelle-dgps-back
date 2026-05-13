package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository;

import com.example.gestionmutuelles.Entity.FederationDemandeAgrement;
import com.example.gestionmutuelles.Enum.StatutDemandeAgrement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FederationDemandeAgrementRepository extends JpaRepository<FederationDemandeAgrement, UUID> {

        /**
         * Vérifie si une demande avec ce code existe déjà
         */
        boolean existsByCode(String code);

        /**
         * Trouve une demande par son code
         */
        Optional<FederationDemandeAgrement> findByCode(String code);

        /**
         * Liste toutes les demandes par statut
         */
        Page<FederationDemandeAgrement> findByStatut(StatutDemandeAgrement statut, Pageable pageable);

        /**
         * Liste toutes les demandes par statut (sans pagination)
         */
        List<FederationDemandeAgrement> findByStatut(StatutDemandeAgrement statut);

        /**
         * Vérifie si un numéro d'immatriculation existe déjà
         */
        boolean existsByNumeroImmatriculation(String numeroImmatriculation);

        /**
         * Trouve une demande par son numéro d'immatriculation
         */
        Optional<FederationDemandeAgrement> findByNumeroImmatriculation(String numeroImmatriculation);

        /**
         * Compte le nombre de demandes par statut
         */
        long countByStatut(StatutDemandeAgrement statut);

        /**
         * Recherche combinée avec filtres optionnels (nom et statut)
         */
        @Query("SELECT f FROM FederationDemandeAgrement f WHERE " +
                        "(:nom IS NULL OR LOWER(f.nom) LIKE LOWER(CONCAT('%', :nom, '%'))) AND " +
                        "(:statut IS NULL OR f.statut = :statut)")
        Page<FederationDemandeAgrement> findByFilters(
                        @Param("nom") String nom,
                        @Param("statut") StatutDemandeAgrement statut,
                        Pageable pageable);

        /**
         * Récupère la demande d'agrément la plus récente pour une fédération donnée
         */
        @Query("SELECT f FROM FederationDemandeAgrement f WHERE f.federationCreee.id = :federationId ORDER BY f.dateApprobation DESC LIMIT 1")
        Optional<FederationDemandeAgrement> findMostRecentByFederationId(@Param("federationId") UUID federationId);
}
