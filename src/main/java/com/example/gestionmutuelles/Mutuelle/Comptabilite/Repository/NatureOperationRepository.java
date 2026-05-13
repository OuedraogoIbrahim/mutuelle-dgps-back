package com.example.gestionmutuelles.Mutuelle.Comptabilite.Repository;

import com.example.gestionmutuelles.Entity.NatureOperation;
import com.example.gestionmutuelles.Enum.SensOperation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository pour la gestion des natures d'opération (par mutuelle)
 */
@Repository
public interface NatureOperationRepository extends JpaRepository<NatureOperation, Long> {

    /**
     * Récupérer une nature par son code et mutuelle (charge la relation Mutuelle)
     */
    @Query("SELECT n FROM NatureOperation n LEFT JOIN FETCH n.mutuelle WHERE n.mutuelle.id = :mutuelleId AND n.code = :code")
    Optional<NatureOperation> findByMutuelleIdAndCode(@Param("mutuelleId") UUID mutuelleId, @Param("code") String code);

    /**
     * Récupérer toutes les natures d'une mutuelle (actives et inactives)
     */
    @Query("SELECT n FROM NatureOperation n LEFT JOIN FETCH n.mutuelle WHERE n.mutuelle.id = :mutuelleId")
    List<NatureOperation> findByMutuelleId(@Param("mutuelleId") UUID mutuelleId);

    /**
     * Récupérer toutes les natures actives d'une mutuelle
     */
    @Query("SELECT n FROM NatureOperation n LEFT JOIN FETCH n.mutuelle WHERE n.mutuelle.id = :mutuelleId AND n.estActif = true")
    List<NatureOperation> findByMutuelleIdAndEstActifTrue(@Param("mutuelleId") UUID mutuelleId);

    /**
     * Récupérer les natures d'un sens particulier (RECETTE ou DEPENSE) et actives
     * d'une mutuelle
     */
    @Query("SELECT n FROM NatureOperation n LEFT JOIN FETCH n.mutuelle WHERE n.mutuelle.id = :mutuelleId AND n.sens = :sens AND n.estActif = true")
    List<NatureOperation> findByMutuelleIdAndSensAndEstActifTrue(@Param("mutuelleId") UUID mutuelleId,
            @Param("sens") SensOperation sens);

    /**
     * Vérifier si un code existe pour une mutuelle
     */
    @Query("SELECT CASE WHEN COUNT(n) > 0 THEN true ELSE false END FROM NatureOperation n WHERE n.mutuelle.id = :mutuelleId AND n.code = :code")
    boolean existsByMutuelleIdAndCode(@Param("mutuelleId") UUID mutuelleId, @Param("code") String code);
}
