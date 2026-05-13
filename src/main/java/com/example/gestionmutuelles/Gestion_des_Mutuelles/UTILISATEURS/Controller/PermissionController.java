package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Controller;

import com.example.gestionmutuelles.Entity.Permission;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.PermissionService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.AuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/permissions")
public class PermissionController {

    private final PermissionService permissionService;
    private final AuditService auditService;

    public PermissionController(PermissionService permissionService, AuditService auditService) {
        this.permissionService = permissionService;
        this.auditService = auditService;
    }

    @PostMapping
    public ResponseEntity<Permission> createPermission(@RequestBody Permission permission, HttpServletRequest request) {
        Permission saved = permissionService.createPermission(permission, request.getRemoteAddr());
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Permission> getPermission(@PathVariable UUID id) {
        return ResponseEntity.ok(permissionService.getPermissionById(id));
    }

    @GetMapping
    public ResponseEntity<List<Permission>> getAllPermissions() {
        return ResponseEntity.ok(permissionService.getAllPermissions());
    }
}
