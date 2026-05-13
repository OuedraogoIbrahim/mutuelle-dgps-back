package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service;

import com.example.gestionmutuelles.Entity.Permission;
import com.example.gestionmutuelles.Enum.StatutAudit;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.PermissionRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final AuditService auditService;

    public PermissionService(PermissionRepository permissionRepository, AuditService auditService) {
        this.permissionRepository = permissionRepository;
        this.auditService = auditService;
    }

    public Permission createPermission(Permission permission, String ipAddress) {
        Permission savedPermission = permissionRepository.save(permission);

        // ⚡ On passe maintenant l'enum StatutAudit.SUCCES
        auditService.logAction(
                null,                     // pas d'utilisateur connecté ici
                "CREATE",                 // action
                "PERMISSION",             // module
                "Permission",             // entité
                savedPermission.getId(),  // id de l'entité
                null,                     // valeurs avant
                permission.toString(),    // valeurs après
                ipAddress,                // IP
                StatutAudit.SUCCES,       // <-- ENUM
                null                      // message d'erreur
        );

        return savedPermission;
    }

    public Permission getPermissionById(UUID id) {
        return permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission non trouvée"));
    }

    public List<Permission> getAllPermissions() {
        return permissionRepository.findAll();
    }
}
