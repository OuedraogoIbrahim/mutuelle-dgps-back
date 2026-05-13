package com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.Repository;

import com.example.gestionmutuelles.Entity.InterMutualite;
import com.example.gestionmutuelles.Enum.StatutConvention;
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
public interface InterMutualiteRepository extends JpaRepository<InterMutualite, UUID> {

    /**
     * Trouver une convention active entre deux mutuelles (bidirectionnelle)
     * Retourne la convention peu importe l'ordre des mutuelles
     */
    @Query("SELECT i FROM InterMutualite i WHERE " +
            "((i.mutuelle1.id = :mutuelle1Id AND i.mutuelle2.id = :mutuelle2Id) OR " +
            "(i.mutuelle1.id = :mutuelle2Id AND i.mutuelle2.id = :mutuelle1Id)) AND " +
            "i.statut = :statut")
    Optional<InterMutualite> findByMutuellePairAndStatut(
            @Param("mutuelle1Id") UUID mutuelle1Id,
            @Param("mutuelle2Id") UUID mutuelle2Id,
            @Param("statut") StatutConvention statut);

    /**
     * Vérifier s'il existe une convention active entre deux mutuelles
     */
    @Query("SELECT CASE WHEN COUNT(i) > 0 THEN true ELSE false END FROM InterMutualite i WHERE " +
            "((i.mutuelle1.id = :mutuelle1Id AND i.mutuelle2.id = :mutuelle2Id) OR " +
            "(i.mutuelle1.id = :mutuelle2Id AND i.mutuelle2.id = :mutuelle1Id)) AND " +
            "i.statut = 'ACTIVE'")
    boolean existsActiveConvention(
            @Param("mutuelle1Id") UUID mutuelle1Id,
            @Param("mutuelle2Id") UUID mutuelle2Id);

    /**
     * Lister toutes les conventions d'une mutuelle (en tant que mutuelle1 ou
     * mutuelle2)
     */
    @Query("SELECT i FROM InterMutualite i LEFT JOIN FETCH i.mutuelle1 LEFT JOIN FETCH i.mutuelle2 WHERE " +
            "(i.mutuelle1.id = :mutuelleId OR i.mutuelle2.id = :mutuelleId) " +
            "ORDER BY i.dateSignature DESC")
    Page<InterMutualite> findByMutuelleId(
            @Param("mutuelleId") UUID mutuelleId,
            Pageable pageable);

    /**
     * Lister toutes les conventions actives d'une mutuelle
     */
    @Query("SELECT i FROM InterMutualite i LEFT JOIN FETCH i.mutuelle1 LEFT JOIN FETCH i.mutuelle2 WHERE " +
            "(i.mutuelle1.id = :mutuelleId OR i.mutuelle2.id = :mutuelleId) AND " +
            "i.statut = 'ACTIVE' " +
            "ORDER BY i.dateSignature DESC")
    List<InterMutualite> findActiveConventionsByMutuelleId(
            @Param("mutuelleId") UUID mutuelleId);

    /**
     * Trouver une convention avec eager loading des mutuelles
     */
    @Query("SELECT i FROM InterMutualite i LEFT JOIN FETCH i.mutuelle1 LEFT JOIN FETCH i.mutuelle2 " +
            "WHERE i.id = :id")
    Optional<InterMutualite> findByIdWithMutuelles(
            @Param("id") UUID id);
}
