package com.example.gestionmutuelles.Gestion_des_Mutuelles.province.repository;

import com.example.gestionmutuelles.Entity.Province;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProvinceRepository extends JpaRepository<Province, UUID> {
    boolean existsByNom(String nom);

    Optional<Province> findByNom(String nom);

    Optional<Province> findByCode(String code);

    long countByRegionId(UUID regionId);
}
