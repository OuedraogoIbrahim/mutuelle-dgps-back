package com.example.gestionmutuelles.Gestion_des_Mutuelles.CONVENTION.Controller;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.CONVENTION.DTO.ConventionDetailResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.CONVENTION.DTO.ConventionListResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.CONVENTION.Service.ConventionAdminService;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Contrôleur pour la gestion des conventions côté admin
 * Accessible uniquement aux rôles ADMIN_DGPS et SUPER_ADMIN
 */
@RestController
@RequestMapping("/api/v1/admin/conventions")
@PreAuthorize("hasAnyRole('ADMIN_DGPS', 'SUPER_ADMIN')")
public class ConventionAdminController {

    private final ConventionAdminService conventionAdminService;

    public ConventionAdminController(ConventionAdminService conventionAdminService) {
        this.conventionAdminService = conventionAdminService;
    }

    /**
     * Liste paginée des conventions avec filtres
     * GET
     * /api/v1/admin/conventions?page=0&size=10&sortBy=createdAt&sortDir=desc&mutuelleId=xxx&centreSanteId=xxx&dateDebut=2024-01-01&dateFin=2024-12-31
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getConventions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) UUID mutuelleId,
            @RequestParam(required = false) UUID centreSanteId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {

        try {
            Sort sort = sortDir.equalsIgnoreCase("asc")
                    ? Sort.by(sortBy).ascending()
                    : Sort.by(sortBy).descending();

            Pageable pageable = PageRequest.of(page, size, sort);

            Page<ConventionListResponse> conventionsPage = conventionAdminService.getConventions(
                    mutuelleId,
                    centreSanteId,
                    dateDebut,
                    page,
                    size,
                    pageable);

            Map<String, Object> response = new HashMap<>();
            response.put("conventions", conventionsPage.getContent());
            response.put("currentPage", conventionsPage.getNumber());
            response.put("totalItems", conventionsPage.getTotalElements());
            response.put("totalPages", conventionsPage.getTotalPages());
            response.put("hasNext", conventionsPage.hasNext());
            response.put("hasPrevious", conventionsPage.hasPrevious());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Détails d'une convention
     * GET /api/v1/admin/conventions/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getConventionDetails(@PathVariable UUID id) {
        try {
            ConventionDetailResponse convention = conventionAdminService.getConventionDetails(id);
            return ResponseEntity.ok(convention);

        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }

    /**
     * Téléchargement du document de convention
     * GET /api/v1/admin/conventions/{id}/document
     */
    @GetMapping("/{id}/document")
    public ResponseEntity<?> downloadDocument(@PathVariable UUID id) {
        try {
            Resource resource = conventionAdminService.getConventionDocument(id);

            String filename = resource.getFilename();
            if (filename == null) {
                filename = "convention.pdf";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .body(resource);

        } catch (IOException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Erreur lors de la lecture du fichier: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);

        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }
}
