package com.example.gestionmutuelles.Mutuelle.Localite.Repository;

import com.example.gestionmutuelles.Entity.Localite;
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
public interface LocaliteRepository extends JpaRepository<Localite, UUID> {

    /**
     * Récupère toutes les localités d'une mutuelle avec pagination
     */
    Page<Localite> findByMutuelleId(UUID mutuelleId, Pageable pageable);

    /**
     * Récupère toutes les localités d'une mutuelle sans pagination
     */
    List<Localite> findByMutuelleId(UUID mutuelleId);

    /**
     * Compte le nombre de localités d'une mutuelle
     */
    long countByMutuelleId(UUID mutuelleId);

    /**
     * Vérifie si une localité avec ce code existe déjà pour une mutuelle
     */
    boolean existsByCodeAndMutuelleId(String code, UUID mutuelleId);

    /**
     * Vérifie si une localité avec ce nom existe déjà pour une mutuelle
     */
    boolean existsByNomAndMutuelleId(String nom, UUID mutuelleId);

    /**
     * Compte le nombre d'adhérents liés à cette localité
     */
    @Query("SELECT COUNT(a) FROM Adherent a WHERE a.localite.id = :localiteId")
    long countAdherentsByLocaliteId(@Param("localiteId") UUID localiteId);

    /**
     * Compte le nombre de personnes à charge liées à cette localité
     */
    @Query("SELECT COUNT(p) FROM PersonneACharge p WHERE p.villageLocalite.id = :localiteId")
    long countPersonnesAChargeByLocaliteId(@Param("localiteId") UUID localiteId);
}
