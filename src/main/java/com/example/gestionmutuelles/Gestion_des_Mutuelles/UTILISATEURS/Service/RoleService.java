package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service;

import com.example.gestionmutuelles.Entity.Role;
import com.example.gestionmutuelles.Enum.StatutAudit;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.RoleRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class RoleService {

    private final RoleRepository roleRepository;
    private final AuditService auditService;

    public RoleService(RoleRepository roleRepository, AuditService auditService) {
        this.roleRepository = roleRepository;
        this.auditService = auditService;
    }

    public Role createRole(Role role, String ipAddress) {
        // Forcer actif à false par défaut lors de la création
        role.setActif(false);

        Role savedRole = roleRepository.save(role);

        // ⚡ Passage de l'enum StatutAudit
        auditService.logAction(
                null, // pas d'utilisateur connecté
                "CREATE", // action
                "ROLE", // module
                "Role", // entité
                savedRole.getId(), // id de l'entité
                null, // valeurs avant
                null, // valeurs après
                ipAddress, // IP
                StatutAudit.SUCCES, // <-- ENUM
                null // message erreur
        );

        return savedRole;
    }

    public Role getRoleById(UUID id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rôle non trouvé"));
    }

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    public Role updateRole(UUID id, Role roleDetails, String ipAddress) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rôle non trouvé"));

        // Mise à jour des champs
        if (roleDetails.getNom() != null) {
            role.setNom(roleDetails.getNom());
        }
        if (roleDetails.getDescription() != null) {
            role.setDescription(roleDetails.getDescription());
        }
        if (roleDetails.getActif() != null) {
            role.setActif(roleDetails.getActif());
        }

        Role updatedRole = roleRepository.save(role);

        // Audit
        auditService.logAction(
                null,
                "UPDATE",
                "ROLE",
                "Role",
                updatedRole.getId(),
                null,
                null,
                ipAddress,
                StatutAudit.SUCCES,
                null);

        return updatedRole;
    }

    // Changer le statut d'un rôle (inverse automatiquement)
    public Role changeRoleStatut(UUID id, String ipAddress) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rôle non trouvé"));

        // Inverser le statut actuel
        role.setActif(!role.getActif());
        Role updatedRole = roleRepository.save(role);

        // Audit
        auditService.logAction(
                null,
                "CHANGE_STATUS",
                "ROLE",
                "Role",
                updatedRole.getId(),
                null,
                null,
                ipAddress,
                StatutAudit.SUCCES,
                null);

        return updatedRole;
    }

    // Supprimer un rôle
    public void deleteRole(UUID id, String ipAddress) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rôle non trouvé"));

        roleRepository.delete(role);

        // Audit
        auditService.logAction(
                null,
                "DELETE",
                "ROLE",
                "Role",
                id,
                null,
                null,
                ipAddress,
                StatutAudit.SUCCES,
                null);
    }
}
