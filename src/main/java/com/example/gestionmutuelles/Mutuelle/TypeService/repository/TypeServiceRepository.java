package com.example.gestionmutuelles.Mutuelle.TypeService.repository;

import com.example.gestionmutuelles.Entity.TypeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TypeServiceRepository extends JpaRepository<TypeService, UUID> {

    // Trouver un type de service actif par ID
    @Query("SELECT ts FROM TypeService ts WHERE ts.id = :id AND ts.deletedAt IS NULL")
    Optional<TypeService> findActiveById(@Param("id") UUID id);

    // Lister tous les types de service actifs d'une mutuelle
    @Query("SELECT ts FROM TypeService ts WHERE ts.mutuelleId = :mutuelleId AND ts.deletedAt IS NULL ORDER BY ts.createdAt DESC")
    Page<TypeService> findByMutuelleId(@Param("mutuelleId") UUID mutuelleId, Pageable pageable);

    // Vérifier si un code existe pour une mutuelle
    @Query("SELECT COUNT(ts) > 0 FROM TypeService ts WHERE ts.code = :code AND ts.mutuelleId = :mutuelleId AND ts.deletedAt IS NULL")
    boolean existsByCodeAndMutuelleId(@Param("code") String code, @Param("mutuelleId") UUID mutuelleId);

    // Compter le nombre de types de service d'une mutuelle (pour génération du
    // code)
    @Query("SELECT COUNT(ts) FROM TypeService ts WHERE ts.mutuelleId = :mutuelleId")
    long countByMutuelleId(@Param("mutuelleId") UUID mutuelleId);

    // Trouver par code
    @Query("SELECT ts FROM TypeService ts WHERE ts.code = :code AND ts.deletedAt IS NULL")
    Optional<TypeService> findByCode(@Param("code") String code);
}
