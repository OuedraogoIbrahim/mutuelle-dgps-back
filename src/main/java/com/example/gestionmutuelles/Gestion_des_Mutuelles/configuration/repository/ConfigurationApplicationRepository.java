package com.example.gestionmutuelles.Gestion_des_Mutuelles.configuration.repository;

import com.example.gestionmutuelles.Entity.ConfigurationApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConfigurationApplicationRepository extends JpaRepository<ConfigurationApplication, String> {

    /**
     * Récupère une configuration par sa clé
     */
    Optional<ConfigurationApplication> findByCle(String cle);

    /**
     * Vérifie si une clé existe
     */
    boolean existsByCle(String cle);
}
