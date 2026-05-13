package com.example.gestionmutuelles.Union.Convention.Repository;

import com.example.gestionmutuelles.Entity.ConventionUnionFederation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ConventionUnionFederationRepository extends JpaRepository<ConventionUnionFederation, UUID> {

    /**
     * Vérifie si une association existe entre une convention union et une
     * fédération
     */
    boolean existsByConventionUnionIdAndFederationId(UUID conventionUnionId, UUID federationId);

    /**
     * Récupère toutes les associations d'une convention union
     */
    List<ConventionUnionFederation> findByConventionUnionId(UUID conventionUnionId);

    /**
     * Récupère toutes les associations d'une fédération
     */
    List<ConventionUnionFederation> findByFederationId(UUID federationId);

    /**
     * Récupère les fédérations d'une liste de conventions
     */
    List<ConventionUnionFederation> findByConventionUnionIdIn(List<UUID> conventionIds);

    /**
     * Supprime l'association entre une convention union et une fédération
     */
    void deleteByConventionUnionIdAndFederationId(UUID conventionUnionId, UUID federationId);

    /**
     * Supprime toutes les associations d'une convention union
     */
    void deleteByConventionUnionId(UUID conventionUnionId);
}
