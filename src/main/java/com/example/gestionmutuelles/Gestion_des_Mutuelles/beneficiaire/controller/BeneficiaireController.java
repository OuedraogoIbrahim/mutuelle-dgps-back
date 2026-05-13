package com.example.gestionmutuelles.Gestion_des_Mutuelles.beneficiaire.controller;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.beneficiaire.dto.BeneficiaireDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.beneficiaire.service.BeneficiaireService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Controller pour la gestion des bénéficiaires (adhérents + personnes à charge)
 * Accessible uniquement aux administrateurs
 */
@RestController
@RequestMapping("/api/v1/admin/beneficiaires")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_DGPS')")
public class BeneficiaireController {

    private final BeneficiaireService beneficiaireService;

    public BeneficiaireController(BeneficiaireService beneficiaireService) {
        this.beneficiaireService = beneficiaireService;
    }

    /**
     * Liste paginée de tous les bénéficiaires avec filtres
     * GET /api/v1/admin/beneficiaires
     */
    @GetMapping
    public ResponseEntity<Page<BeneficiaireDTO>> getAllBeneficiaires(
            @RequestParam(required = false) UUID mutuelleId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateAdhesionDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateAdhesionFin,
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) String prenom,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<BeneficiaireDTO> beneficiaires = beneficiaireService.getAllBeneficiaires(
                mutuelleId,
                dateAdhesionDebut,
                dateAdhesionFin,
                nom,
                prenom,
                pageable);

        return ResponseEntity.ok(beneficiaires);
    }

    /**
     * Détails d'un bénéficiaire (adhérent ou personne à charge)
     * GET /api/v1/admin/beneficiaires/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<BeneficiaireDTO> getBeneficiaireById(
            @PathVariable UUID id,
            @RequestParam String type) {

        BeneficiaireDTO beneficiaire = beneficiaireService.getBeneficiaireById(id, type);
        return ResponseEntity.ok(beneficiaire);
    }
}
