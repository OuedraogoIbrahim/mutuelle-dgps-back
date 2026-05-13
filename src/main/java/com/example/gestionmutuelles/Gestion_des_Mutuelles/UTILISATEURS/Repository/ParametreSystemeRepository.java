package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository;


import com.example.gestionmutuelles.Entity.ParametreSysteme;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ParametreSystemeRepository extends JpaRepository<ParametreSysteme, UUID> {
    Optional<ParametreSysteme> findByCle(String cle);
    Boolean existsByCle(String cle);
}
