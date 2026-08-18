package com.example.gestionmutuelles.Gestion_des_Mutuelles.province.controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.dto.ProvinceCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.dto.ProvinceImportResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.dto.ProvinceResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.dto.ProvinceUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.service.ProvinceService;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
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
@RequestMapping("/api/v1/provinces")
public class ProvinceController {

    private final ProvinceService service;

    public ProvinceController(ProvinceService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> creer(
            @Valid @RequestBody ProvinceCreateRequest request,
            HttpServletRequest httpRequest) {
        try {
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String roleName = currentUser.getRole().getNom();

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message", "Vous n'avez pas les permissions necessaires pour creer une province.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            ProvinceResponse response = service.creerProvince(request);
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
                    "message", "Erreur serveur lors de la creation de la province: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> modifier(
            @PathVariable UUID id,
            @Valid @RequestBody ProvinceUpdateRequest request,
            HttpServletRequest httpRequest) {
        try {
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String roleName = currentUser.getRole().getNom();

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message", "Vous n'avez pas les permissions necessaires pour modifier une province.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            ProvinceResponse response = service.modifierProvince(id, request);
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
                    "message", "Erreur serveur lors de la modification de la province: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable UUID id) {
        try {
            ProvinceResponse response = service.getProvince(id);
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "NOT_FOUND"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la recuperation de la province: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @GetMapping
    public ResponseEntity<?> lister() {
        try {
            List<ProvinceResponse> provinces = service.listerProvinces();
            return ResponseEntity.ok(provinces);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la recuperation des provinces: " + e.getMessage(),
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
                        "message", "Vous n'avez pas les permissions necessaires pour supprimer une province.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            service.supprimerProvince(id);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Province supprimee avec succes"));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "NOT_FOUND"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la suppression de la province: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    // ── Export Excel ──────────────────────────────────────────────────────────

    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exporterExcel() {
        try {
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String roleName = currentUser.getRole().getNom();

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            byte[] excelBytes = service.exporterProvincesEnExcel();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDisposition(ContentDisposition.attachment().filename("provinces.xlsx").build());
            return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ── Import Excel ──────────────────────────────────────────────────────────

    @PostMapping("/import/excel")
    public ResponseEntity<?> importerExcel(@RequestParam("file") MultipartFile file) {
        try {
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String roleName = currentUser.getRole().getNom();

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message", "Vous n'avez pas les permissions necessaires pour importer des provinces.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            ProvinceImportResponse response = service.importerProvincesDepuisExcel(file);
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
                    "message", "Erreur serveur lors de l'import Excel des provinces: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName()));
        }
    }
}
