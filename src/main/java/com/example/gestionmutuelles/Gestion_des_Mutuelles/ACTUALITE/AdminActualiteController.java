package com.example.gestionmutuelles.Gestion_des_Mutuelles.ACTUALITE;

import com.example.gestionmutuelles.Enum.StatutActualite;
import com.example.gestionmutuelles.Enum.TypeSoumettant;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * Controller pour la gestion des actualités côté admin
 */
@RestController
@RequestMapping("/api/v1/admin/actualites")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_DGPS')")
public class AdminActualiteController {

    private final AdminActualiteService adminActualiteService;

    public AdminActualiteController(AdminActualiteService adminActualiteService) {
        this.adminActualiteService = adminActualiteService;
    }

    /**
     * Récupère toutes les actualités (toutes mutuelles)
     * Avec filtres combinables, par défaut exclut les BROUILLON
     */
    @GetMapping
    public ResponseEntity<Page<ActualiteAdminDTO>> getAllActualites(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) StatutActualite statut,
            @RequestParam(required = false) UUID mutuelleId,
            @RequestParam(required = false) TypeSoumettant typeSoumettant) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        // Utiliser la nouvelle méthode qui permet de combiner les filtres
        Page<ActualiteAdminDTO> actualites = adminActualiteService.getActualites(
                typeSoumettant, statut, mutuelleId, pageable);

        return ResponseEntity.ok(actualites);
    }

    /**
     * Récupère une actualité par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ActualiteAdminDTO> getActualite(@PathVariable UUID id) {
        ActualiteAdminDTO actualite = adminActualiteService.getActualite(id);
        return ResponseEntity.ok(actualite);
    }

    /**
     * Valide une actualité (SOUMIS → PUBLIE)
     */
    @PutMapping("/{id}/valider")
    public ResponseEntity<ActualiteAdminDTO> validerActualite(
            @PathVariable UUID id,
            @Valid @RequestBody ValidationActualiteDTO validationDTO) {
        ActualiteAdminDTO actualite = adminActualiteService.validerActualite(id, validationDTO.getDateValidite());
        return ResponseEntity.ok(actualite);
    }

    /**
     * Rejette une actualité (SOUMIS → REJETE)
     */
    @PutMapping("/{id}/rejeter")
    public ResponseEntity<ActualiteAdminDTO> rejeterActualite(
            @PathVariable UUID id,
            @Valid @RequestBody RejetActualiteDTO rejetDTO) {
        ActualiteAdminDTO actualite = adminActualiteService.rejeterActualite(id, rejetDTO.getMotifRejet());
        return ResponseEntity.ok(actualite);
    }

    /**
     * Archive une actualité (PUBLIE → ARCHIVE)
     */
    @PutMapping("/{id}/archiver")
    public ResponseEntity<ActualiteAdminDTO> archiverActualite(@PathVariable UUID id) {
        ActualiteAdminDTO actualite = adminActualiteService.archiverActualite(id);
        return ResponseEntity.ok(actualite);
    }

    /**
     * Modifie la date de validité d'une actualité publiée
     */
    @PutMapping("/{id}/date-validite")
    public ResponseEntity<ActualiteAdminDTO> updateDateValidite(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateDateValiditeDTO updateDTO) {
        ActualiteAdminDTO actualite = adminActualiteService.updateDateValidite(id, updateDTO.getDateValidite());
        return ResponseEntity.ok(actualite);
    }

    /**
     * Supprime une actualité
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerActualite(@PathVariable UUID id) {
        adminActualiteService.supprimerActualite(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Crée une actualité admin (avec image optionnelle)
     * Statut PUBLIE directement, pas de mutuelle associée
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ActualiteAdminDTO> creerActualiteAdmin(
            @RequestPart("actualite") String actualiteJson,
            @RequestPart(value = "image", required = false) MultipartFile image) {

        try {
            // Convertir le JSON en DTO
            ObjectMapper objectMapper = new ObjectMapper();
            AdminActualiteCreateDTO createDTO = objectMapper.readValue(actualiteJson, AdminActualiteCreateDTO.class);

            ActualiteAdminDTO created = adminActualiteService.creerActualiteAdmin(createDTO, image);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la création de l'actualité: " + e.getMessage(), e);
        }
    }

    /**
     * Modifie une actualité admin (sans changer l'image)
     * Uniquement pour les actualités admin (mutuelle_id = null)
     */
    @PutMapping("/{id}/modifier")
    public ResponseEntity<ActualiteAdminDTO> modifierActualiteAdmin(
            @PathVariable UUID id,
            @Valid @RequestBody AdminActualiteUpdateDTO updateDTO) {

        ActualiteAdminDTO updated = adminActualiteService.modifierActualiteAdmin(id, updateDTO);
        return ResponseEntity.ok(updated);
    }

    /**
     * Modifie l'image d'une actualité admin
     * Uniquement pour les actualités admin (mutuelle_id = null)
     */
    @PutMapping(value = "/{id}/modifier/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ActualiteAdminDTO> modifierImageActualiteAdmin(
            @PathVariable UUID id,
            @RequestPart("image") MultipartFile image) {

        ActualiteAdminDTO updated = adminActualiteService.modifierImageActualiteAdmin(id, image);
        return ResponseEntity.ok(updated);
    }
}
