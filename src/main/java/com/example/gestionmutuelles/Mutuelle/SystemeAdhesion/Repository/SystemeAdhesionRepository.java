package com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Repository;

import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Entity.SystemeAdhesion;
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
public interface SystemeAdhesionRepository extends JpaRepository<SystemeAdhesion, UUID> {

    /**
     * Trouve un système d'adhésion par son code
     */
    Optional<SystemeAdhesion> findByCode(String code);

    /**
     * Trouve tous les systèmes d'adhésion d'une mutuelle
     */
    List<SystemeAdhesion> findByMutuelle(Mutuelle mutuelle);

    /**
     * Trouve tous les systèmes d'adhésion d'une mutuelle avec pagination
     */
    Page<SystemeAdhesion> findByMutuelle(Mutuelle mutuelle, Pageable pageable);

    /**
     * Trouve tous les systèmes d'adhésion d'une mutuelle par ID
     */
    List<SystemeAdhesion> findByMutuelleId(UUID mutuelleId);

    /**
     * Trouve tous les systèmes d'adhésion d'une mutuelle par ID avec pagination
     */
    Page<SystemeAdhesion> findByMutuelleId(UUID mutuelleId, Pageable pageable);

    /**
     * Trouve les systèmes d'adhésion par statut
     */
    Page<SystemeAdhesion> findByStatut(String statut, Pageable pageable);

    /**
     * Trouve les systèmes d'adhésion d'une mutuelle par statut
     */
    Page<SystemeAdhesion> findByMutuelleIdAndStatut(UUID mutuelleId, String statut, Pageable pageable);

    /**
     * Recherche par libellé
     */
    Page<SystemeAdhesion> findByLibelleContainingIgnoreCase(String libelle, Pageable pageable);

    /**
     * Recherche par libellé pour une mutuelle
     */
    Page<SystemeAdhesion> findByMutuelleIdAndLibelleContainingIgnoreCase(UUID mutuelleId, String libelle,
            Pageable pageable);

    /**
     * Vérifie si un code existe pour une mutuelle
     */
    boolean existsByMutuelleIdAndCode(UUID mutuelleId, String code);

    /**
     * Compte les systèmes d'adhésion d'une mutuelle
     */
    long countByMutuelleId(UUID mutuelleId);

    /**
     * Trouve le dernier code généré pour une mutuelle
     */
    @Query("SELECT s FROM SystemeAdhesion s WHERE s.mutuelle.id = :mutuelleId ORDER BY s.code DESC")
    List<SystemeAdhesion> findLastCodeByMutuelleId(@Param("mutuelleId") UUID mutuelleId, Pageable pageable);
}
