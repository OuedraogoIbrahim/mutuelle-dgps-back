package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository;

import com.example.gestionmutuelles.Entity.UnionDemandeAgrement;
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
public interface UnionDemandeAgrementRepository extends JpaRepository<UnionDemandeAgrement, UUID> {

        /**
         * Vérifie si une demande avec ce code existe déjà
         */
        boolean existsByCode(String code);

        /**
         * Trouve une demande par son code
         */
        Optional<UnionDemandeAgrement> findByCode(String code);

        /**
         * Liste toutes les demandes par statut
         */
        Page<UnionDemandeAgrement> findByDemandeStatut(StatutDemandeAgrement statut, Pageable pageable);

        /**
         * Liste toutes les demandes par statut (sans pagination)
         */
        List<UnionDemandeAgrement> findByDemandeStatut(StatutDemandeAgrement statut);

        /**
         * Vérifie si un numéro d'immatriculation existe déjà
         */
        boolean existsByNumeroImmatriculation(String numeroImmatriculation);

        /**
         * Trouve une demande par son numéro d'immatriculation
         */
        Optional<UnionDemandeAgrement> findByNumeroImmatriculation(String numeroImmatriculation);

        /**
         * Trouve les demandes par région
         */
        List<UnionDemandeAgrement> findByRegionId(UUID regionId);

        /**
         * Trouve les demandes par fédération
         */
        List<UnionDemandeAgrement> findByFederationId(UUID federationId);

        /**
         * Compte le nombre de demandes par statut
         */
        long countByDemandeStatut(StatutDemandeAgrement demandeStatut);

        /**
         * Recherche combinée avec filtres optionnels (nom et statut)
         */
        @Query("SELECT u FROM UnionDemandeAgrement u WHERE " +
                        "(:nom IS NULL OR LOWER(u.intitule) LIKE LOWER(CONCAT('%', :nom, '%'))) AND " +
                        "(:statut IS NULL OR u.demandeStatut = :statut)")
        Page<UnionDemandeAgrement> findByFilters(
                        @Param("nom") String nom,
                        @Param("statut") StatutDemandeAgrement statut,
                        Pageable pageable);

        /**
         * Récupère la demande d'agrément la plus récente pour une union donnée
         */
        @Query("SELECT u FROM UnionDemandeAgrement u WHERE u.unionCreee.id = :unionId ORDER BY u.dateApprobation DESC LIMIT 1")
        Optional<UnionDemandeAgrement> findMostRecentByUnionId(@Param("unionId") UUID unionId);
}
