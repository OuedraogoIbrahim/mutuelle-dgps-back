package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository;

import com.example.gestionmutuelles.Entity.RolePermission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RolePermissionRepository extends JpaRepository<RolePermission, UUID> {

    // 🔹 Récupérer toutes les permissions d’un rôle
    List<RolePermission> findByRoleId(UUID roleId);

    // 🔹 Récupérer une permission précise d’un rôle
    Optional<RolePermission> findByRoleIdAndPermissionId(UUID roleId, UUID permissionId);

    // 🔹 Vérifier existence (UTILISÉ DANS LE SEED)
    boolean existsByRoleIdAndPermissionId(UUID roleId, UUID permissionId);

    // 🔹 Supprimer toutes les permissions d’un rôle (utile admin)
    void deleteByRoleId(UUID roleId);
}
