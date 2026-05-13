package com.example.gestionmutuelles.Union.Convention.Repository;

import com.example.gestionmutuelles.Entity.ConventionUnionCentreSante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ConventionUnionCentreSanteRepository extends JpaRepository<ConventionUnionCentreSante, UUID> {

    /**
     * Vérifie si une association existe entre une convention union et un centre
     */
    boolean existsByConventionUnionIdAndCentreSanteId(UUID conventionUnionId, UUID centreSanteId);

    /**
     * Récupère toutes les associations d'une convention union
     */
    List<ConventionUnionCentreSante> findByConventionUnionId(UUID conventionUnionId);

    /**
     * Récupère toutes les associations d'un centre de santé
     */
    List<ConventionUnionCentreSante> findByCentreSanteId(UUID centreSanteId);

    /**
     * Récupère les centres de santé d'une liste de conventions
     */
    List<ConventionUnionCentreSante> findByConventionUnionIdIn(List<UUID> conventionIds);

    /**
     * Supprime l'association entre une convention union et un centre
     */
    void deleteByConventionUnionIdAndCentreSanteId(UUID conventionUnionId, UUID centreSanteId);

    /**
     * Supprime toutes les associations d'une convention union
     */
    void deleteByConventionUnionId(UUID conventionUnionId);
}
