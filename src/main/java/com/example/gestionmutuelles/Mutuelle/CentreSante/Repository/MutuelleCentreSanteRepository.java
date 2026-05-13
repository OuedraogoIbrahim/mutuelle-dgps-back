package com.example.gestionmutuelles.Mutuelle.CentreSante.Repository;

import com.example.gestionmutuelles.Entity.MutuelleCentreSante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MutuelleCentreSanteRepository extends JpaRepository<MutuelleCentreSante, UUID> {

    /**
     * Vérifie si une association existe déjà entre une mutuelle et un centre
     */
    boolean existsByMutuelleIdAndCentreSanteId(UUID mutuelleId, UUID centreSanteId);

    /**
     * Récupère l'association entre une mutuelle et un centre
     */
    Optional<MutuelleCentreSante> findByMutuelleIdAndCentreSanteId(UUID mutuelleId, UUID centreSanteId);

    /**
     * Récupère tous les centres d'une mutuelle
     */
    List<MutuelleCentreSante> findByMutuelleId(UUID mutuelleId);

    /**
     * Récupère toutes les mutuelles d'un centre
     */
    List<MutuelleCentreSante> findByCentreSanteId(UUID centreSanteId);

    /**
     * Supprime l'association entre une mutuelle et un centre
     */
    void deleteByMutuelleIdAndCentreSanteId(UUID mutuelleId, UUID centreSanteId);

    /**
     * Compte les centres associés à une mutuelle
     */
    @Query("SELECT COUNT(m) FROM MutuelleCentreSante m WHERE m.mutuelle.id = :mutuelleId")
    Long countByMutuelleId(@Param("mutuelleId") UUID mutuelleId);
}
