package com.example.gestionmutuelles.Mutuelle.Pack.repository;

import com.example.gestionmutuelles.Entity.Pack;
import com.example.gestionmutuelles.Enum.StatutMutuelle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

@Repository
public interface PackRepository extends JpaRepository<Pack, UUID> {

    // Trouver un pack actif par ID
    @Query("SELECT p FROM Pack p WHERE p.id = :id AND p.deletedAt IS NULL")
    Optional<Pack> findActiveById(@Param("id") UUID id);

    // Lister tous les packs actifs d'une mutuelle
    @Query("SELECT p FROM Pack p WHERE p.mutuelleId = :mutuelleId AND p.deletedAt IS NULL ORDER BY p.createdAt DESC")
    Page<Pack> findByMutuelleId(@Param("mutuelleId") UUID mutuelleId, Pageable pageable);

    // Lister tous les packs actifs d'une mutuelle sans pagination (pour
    // statistiques)
    @Query("SELECT p FROM Pack p WHERE p.mutuelleId = :mutuelleId AND p.deletedAt IS NULL ORDER BY p.createdAt DESC")
    List<Pack> findPackListByMutuelleId(@Param("mutuelleId") UUID mutuelleId);

    // Vérifier si un libellé existe pour une mutuelle
    @Query("SELECT COUNT(p) > 0 FROM Pack p WHERE p.libelle = :libelle AND p.mutuelleId = :mutuelleId AND p.deletedAt IS NULL")
    boolean existsByLibelleAndMutuelleId(@Param("libelle") String libelle, @Param("mutuelleId") UUID mutuelleId);

    // Lister les packs actifs d'une mutuelle avec filtre par statut
    @Query("SELECT p FROM Pack p WHERE p.mutuelleId = :mutuelleId AND p.statut = :statut AND p.deletedAt IS NULL ORDER BY p.createdAt DESC")
    Page<Pack> findByMutuelleIdAndStatut(@Param("mutuelleId") UUID mutuelleId, @Param("statut") StatutMutuelle statut,
            Pageable pageable);

    // Récupérer les services associés à un pack via l'entité PackService
    @Query("SELECT ps.serviceId FROM PackService ps WHERE ps.packId = :packId")
    List<java.util.UUID> findServiceIdsByPackId(@Param("packId") UUID packId);
}
