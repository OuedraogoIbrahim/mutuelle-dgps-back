package com.example.gestionmutuelles.Gestion_des_Mutuelles.region.repository;

import com.example.gestionmutuelles.Entity.Region;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RegionRepository extends JpaRepository<Region, UUID> {

    boolean existsByNom(String nom);

    Optional<Region> findByNom(String nom);

    Optional<Region> findByCode(String code);
}
