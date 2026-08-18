package com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.repository;

import com.example.gestionmutuelles.Entity.Commune;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CommuneRepository extends JpaRepository<Commune, UUID> {
    boolean existsByNom(String nom);

    Optional<Commune> findByNom(String nom);

    Optional<Commune> findByCode(String code);

    long countByProvinceId(UUID provinceId);
}

