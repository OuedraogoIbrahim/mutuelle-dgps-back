package com.example.gestionmutuelles.Mutuelle.Convention.Repository;

import com.example.gestionmutuelles.Entity.ConventionCentreSante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ConventionCentreSanteRepository extends JpaRepository<ConventionCentreSante, UUID> {

    /**
     * Vérifie si une association existe entre une convention et un centre
     */
    boolean existsByConventionIdAndCentreSanteId(UUID conventionId, UUID centreSanteId);

    /**
     * Récupère toutes les associations d'une convention
     */
    List<ConventionCentreSante> findByConventionId(UUID conventionId);

    /**
     * Récupère toutes les associations d'un centre de santé
     */
    List<ConventionCentreSante> findByCentreSanteId(UUID centreSanteId);

    /**
     * Récupère les centres de santé d'une liste de conventions
     */
    List<ConventionCentreSante> findByConventionIdIn(List<UUID> conventionIds);

    /**
     * Supprime l'association entre une convention et un centre
     */
    void deleteByConventionIdAndCentreSanteId(UUID conventionId, UUID centreSanteId);

    /**
     * Supprime toutes les associations d'une convention
     */
    void deleteByConventionId(UUID conventionId);
}
