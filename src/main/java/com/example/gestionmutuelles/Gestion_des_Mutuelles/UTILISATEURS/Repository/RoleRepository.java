package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository;

import com.example.gestionmutuelles.Entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RoleRepository extends JpaRepository<Role, UUID> {
    Optional<Role> findByNom(String nom);
}
