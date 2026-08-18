package com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto.CommuneCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto.CommuneImportResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto.CommuneResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto.CommuneUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.service.CommuneService;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/communes")
public class CommuneController {

    private final CommuneService service;

    public CommuneController(CommuneService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> creer(
            @Valid @RequestBody CommuneCreateRequest request,
            HttpServletRequest httpRequest) {
        try {
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String roleName = currentUser.getRole().getNom();

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message", "Vous n'avez pas les permissions nécessaires pour créer une commune.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            CommuneResponse response = service.creerCommune(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la création de la commune: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> modifier(
            @PathVariable UUID id,
            @Valid @RequestBody CommuneUpdateRequest request,
            HttpServletRequest httpRequest) {
        try {
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String roleName = currentUser.getRole().getNom();

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message", "Vous n'avez pas les permissions nécessaires pour modifier une commune.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            CommuneResponse response = service.modifierCommune(id, request);
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "NOT_FOUND"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la modification de la commune: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable UUID id) {
        try {
            CommuneResponse response = service.getCommune(id);
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "NOT_FOUND"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la récupération de la commune: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @GetMapping
    public ResponseEntity<?> lister(Pageable pageable) {
        try {
            Page<CommuneResponse> communes = service.listerCommunes(pageable);
            return ResponseEntity.ok(communes);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la récupération des communes: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @GetMapping("/all")
    public ResponseEntity<?> listerTout() {
        try {
            List<CommuneResponse> communes = service.listerToutesCommunes();
            return ResponseEntity.ok(communes);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la récupération de toutes les communes: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String roleName = currentUser.getRole().getNom();

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message", "Vous n'avez pas les permissions nécessaires pour supprimer une commune.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            service.supprimerCommune(id);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Commune supprimée avec succès"));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "NOT_FOUND"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la suppression de la commune: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exporterExcel() {
        try {
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String roleName = currentUser.getRole().getNom();

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            byte[] excelBytes = service.exporterCommunesEnExcel();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDisposition(ContentDisposition.attachment().filename("communes.xlsx").build());
            return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/import/excel")
    public ResponseEntity<?> importerExcel(@RequestParam("file") MultipartFile file) {
        try {
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String roleName = currentUser.getRole().getNom();

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message", "Vous n'avez pas les permissions nécessaires pour importer des communes.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            CommuneImportResponse response = service.importerCommunesDepuisExcel(file);
            return ResponseEntity.ok(Map.of(
                    "success", response.isSuccess(),
                    "message", response.getMessage(),
                    "createdCount", response.getCreatedCount(),
                    "updatedCount", response.getUpdatedCount(),
                    "skippedCount", response.getSkippedCount(),
                    "errors", response.getErrors()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de l'import Excel des communes: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName()));
        }
    }
}
