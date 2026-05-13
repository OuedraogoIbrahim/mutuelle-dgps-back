package com.example.gestionmutuelles.Mutuelle.Pack.repository;

import com.example.gestionmutuelles.Entity.PackService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PackServiceRepository extends JpaRepository<PackService, UUID> {

    // Trouver tous les services d'un pack
    @Query("SELECT ps FROM PackService ps WHERE ps.packId = :packId")
    List<PackService> findByPackId(@Param("packId") UUID packId);

    // Trouver tous les packs d'un service
    @Query("SELECT ps FROM PackService ps WHERE ps.serviceId = :serviceId")
    List<PackService> findByServiceId(@Param("serviceId") UUID serviceId);

    // Compter le nombre de services dans un pack
    @Query("SELECT COUNT(ps) FROM PackService ps WHERE ps.packId = :packId")
    long countByPackId(@Param("packId") UUID packId);

    // Supprimer tous les services d'un pack
    @Modifying
    @Query("DELETE FROM PackService ps WHERE ps.packId = :packId")
    void deleteByPackId(@Param("packId") UUID packId);

    // Supprimer toutes les liaisons d'un service (utilisé lors de la modification)
    @Modifying
    @Query("DELETE FROM PackService ps WHERE ps.serviceId = :serviceId")
    void deleteByServiceId(@Param("serviceId") UUID serviceId);

    // Vérifier si un service est déjà dans un pack
    @Query("SELECT COUNT(ps) > 0 FROM PackService ps WHERE ps.packId = :packId AND ps.serviceId = :serviceId")
    boolean existsByPackIdAndServiceId(@Param("packId") UUID packId, @Param("serviceId") UUID serviceId);
}
