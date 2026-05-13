package com.example.gestionmutuelles.Mutuelle.Parrain.repository;

import com.example.gestionmutuelles.Entity.Parrain;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository pour les parrains
 */
@Repository
public interface ParrainRepository extends JpaRepository<Parrain, UUID> {

    /**
     * Trouve tous les parrains d'une mutuelle (non supprimés)
     */
    Page<Parrain> findByMutuelleIdAndDeletedAtIsNull(UUID mutuelleId, Pageable pageable);

    /**
     * Trouve un parrain par ID et mutuelle (non supprimé)
     */
    Optional<Parrain> findByIdAndMutuelleIdAndDeletedAtIsNull(UUID id, UUID mutuelleId);

    /**
     * Trouve un parrain par matricule
     */
    Optional<Parrain> findByMatriculeAndDeletedAtIsNull(String matricule);

    /**
     * Compte le nombre de parrains d'une mutuelle pour générer le prochain
     * matricule
     */
    @Query("SELECT COUNT(p) FROM Parrain p WHERE p.mutuelle.id = :mutuelleId")
    long countByMutuelleId(UUID mutuelleId);

    /**
     * Vérifie si un matricule existe déjà
     */
    boolean existsByMatricule(String matricule);

    /**
     * Compte tous les parrains non supprimés
     */
    long countByDeletedAtIsNull();
}
