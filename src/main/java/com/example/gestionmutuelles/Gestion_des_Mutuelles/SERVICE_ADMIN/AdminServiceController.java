package com.example.gestionmutuelles.Gestion_des_Mutuelles.SERVICE_ADMIN;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controller pour la gestion des services standards côté admin
 */
@RestController
@RequestMapping("/api/v1/admin/services-standards")
@PreAuthorize("hasRole('ADMIN')")
public class AdminServiceController {

    private final AdminServiceService adminServiceService;

    public AdminServiceController(AdminServiceService adminServiceService) {
        this.adminServiceService = adminServiceService;
    }

    /**
     * Liste tous les services standards
     */
    @GetMapping
    public ResponseEntity<Page<AdminServiceDTO>> getAllServicesStandards(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<AdminServiceDTO> services = adminServiceService.getAllServicesStandards(pageable);
        return ResponseEntity.ok(services);
    }

    /**
     * Récupère un service standard par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<AdminServiceDTO> getServiceStandard(@PathVariable UUID id) {
        AdminServiceDTO service = adminServiceService.getServiceStandard(id);
        return ResponseEntity.ok(service);
    }

    /**
     * Crée un nouveau service standard
     */
    @PostMapping
    public ResponseEntity<AdminServiceDTO> createServiceStandard(
            @Valid @RequestBody AdminServiceDTO createDTO) {

        AdminServiceDTO created = adminServiceService.createServiceStandard(createDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Met à jour un service standard
     */
    @PutMapping("/{id}")
    public ResponseEntity<AdminServiceDTO> updateServiceStandard(
            @PathVariable UUID id,
            @Valid @RequestBody AdminServiceDTO updateDTO) {

        AdminServiceDTO updated = adminServiceService.updateServiceStandard(id, updateDTO);
        return ResponseEntity.ok(updated);
    }

    /**
     * Supprime définitivement un service standard
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteServiceStandard(@PathVariable UUID id) {
        adminServiceService.deleteServiceStandard(id);
        return ResponseEntity.noContent().build();
    }
}
