package com.example.gestionmutuelles.Mutuelle.Comptabilite.Controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Enum.SensOperation;
import com.example.gestionmutuelles.Mutuelle.Comptabilite.DTO.JournalResponse;
import com.example.gestionmutuelles.Mutuelle.Comptabilite.DTO.NatureOperationDTO;
import com.example.gestionmutuelles.Mutuelle.Comptabilite.DTO.NatureOperationRequest;
import com.example.gestionmutuelles.Mutuelle.Comptabilite.DTO.NatureOperationUpdateRequest;
import com.example.gestionmutuelles.Mutuelle.Comptabilite.DTO.OperationDTO;
import com.example.gestionmutuelles.Mutuelle.Comptabilite.DTO.OperationRequest;
import com.example.gestionmutuelles.Mutuelle.Comptabilite.DTO.StatistiquesComptabiliteDTO;
import com.example.gestionmutuelles.Mutuelle.Comptabilite.Service.ComptabiliteService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Controller pour les opérations comptables des mutuelles
 * Endpoints: /api/v1/mutuelle/comptabilite
 */
@RestController
@RequestMapping("/api/v1/mutuelle/comptabilite")
@PreAuthorize("hasRole('GESTIONNAIRE_MUTUELLE')")
public class ComptabiliteController {

    private final ComptabiliteService comptabiliteService;

    public ComptabiliteController(ComptabiliteService comptabiliteService) {
        this.comptabiliteService = comptabiliteService;
    }

    /**
     * Récupère l'utilisateur connecté
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    /**
     * Récupère l'ID de la mutuelle de l'utilisateur connecté
     */
    private UUID getCurrentMutuelleId() {
        User user = getCurrentUser();
        if (user.getMutuelleId() == null) {
            throw new RuntimeException("Aucune mutuelle associée à ce compte");
        }
        return user.getMutuelleId();
    }

    /**
     * ============ OPÉRATIONS ============
     */

    /**
     * Créer une nouvelle opération
     * POST /api/v1/mutuelle/comptabilite/operations
     */
    @PostMapping("/operations")
    public ResponseEntity<Map<String, Object>> creerOperation(@Valid @RequestBody OperationRequest request) {
        try {
            UUID mutuelleId = getCurrentMutuelleId();
            OperationDTO operation = comptabiliteService.creerOperation(mutuelleId, request);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Opération créée avec succès");
            response.put("data", operation);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la création de l'opération");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Lister les opérations avec pagination et filtres optionnels
     * GET
     * /api/v1/mutuelle/comptabilite/operations?page=0&size=10&sort=dateOperation&dateDebut=2026-03-01&dateFin=2026-03-31&sens=RECETTE&libelle=cotisation
     */
    @GetMapping("/operations")
    public ResponseEntity<Map<String, Object>> listerOperations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "dateOperation") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection,
            @RequestParam(required = false) LocalDate dateDebut,
            @RequestParam(required = false) LocalDate dateFin,
            @RequestParam(required = false) SensOperation sens,
            @RequestParam(required = false) String libelle) {
        try {
            UUID mutuelleId = getCurrentMutuelleId();

            Sort sort = sortDirection.equalsIgnoreCase("asc")
                    ? Sort.by(sortBy).ascending()
                    : Sort.by(sortBy).descending();

            Pageable pageable = PageRequest.of(page, size, sort);
            Page<OperationDTO> operations = comptabiliteService.listerOperationsAvecFiltres(
                    mutuelleId, dateDebut, dateFin, sens, libelle, pageable);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", operations.getContent());
            response.put("currentPage", operations.getNumber());
            response.put("totalItems", operations.getTotalElements());
            response.put("totalPages", operations.getTotalPages());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération des opérations");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Lister les opérations entre deux dates
     * GET
     * /api/v1/mutuelle/comptabilite/operations/dates?dateDebut=2026-03-01&dateFin=2026-03-31
     */
    @GetMapping("/operations/dates")
    public ResponseEntity<Map<String, Object>> listerOperationsEntreDates(
            @RequestParam LocalDate dateDebut,
            @RequestParam LocalDate dateFin) {
        try {
            UUID mutuelleId = getCurrentMutuelleId();
            List<OperationDTO> operations = comptabiliteService.listerOperationsEntreDates(
                    mutuelleId, dateDebut, dateFin);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", operations);
            response.put("dateDebut", dateDebut);
            response.put("dateFin", dateFin);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération des opérations");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Lister les opérations par sens (RECETTE ou DEPENSE)
     * GET /api/v1/mutuelle/comptabilite/operations/sens?type=RECETTE
     */
    @GetMapping("/operations/sens")
    public ResponseEntity<Map<String, Object>> listerOperationsParSens(
            @RequestParam SensOperation type) {
        try {
            UUID mutuelleId = getCurrentMutuelleId();
            List<OperationDTO> operations = comptabiliteService.listerOperationsParSens(mutuelleId, type);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", operations);
            response.put("sens", type.name());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération des opérations");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Récupérer une opération par ID
     * GET /api/v1/mutuelle/comptabilite/operations/{operationId}
     */
    @GetMapping("/operations/{operationId}")
    public ResponseEntity<Map<String, Object>> obtenirOperation(@PathVariable UUID operationId) {
        try {
            OperationDTO operation = comptabiliteService.obtenirOperation(operationId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", operation);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Opération non trouvée");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération de l'opération");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * ============ JOURNAL ============
     */

    /**
     * Obtenir le journal complet avec totaux
     * GET /api/v1/mutuelle/comptabilite/journal
     */
    @GetMapping("/journal")
    public ResponseEntity<Map<String, Object>> obtenirJournal() {
        try {
            UUID mutuelleId = getCurrentMutuelleId();
            JournalResponse journal = comptabiliteService.obtenirJournal(mutuelleId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", journal);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération du journal");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Obtenir le journal entre deux dates
     * GET
     * /api/v1/mutuelle/comptabilite/journal/dates?dateDebut=2026-03-01&dateFin=2026-03-31
     */
    @GetMapping("/journal/dates")
    public ResponseEntity<Map<String, Object>> obtenirJournalEntreDates(
            @RequestParam LocalDate dateDebut,
            @RequestParam LocalDate dateFin) {
        try {
            UUID mutuelleId = getCurrentMutuelleId();
            JournalResponse journal = comptabiliteService.obtenirJournalEntreDates(mutuelleId, dateDebut, dateFin);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", journal);
            response.put("dateDebut", dateDebut);
            response.put("dateFin", dateFin);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération du journal");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * ============ NATURES ============
     */

    /**
     * Lister TOUTES les natures d'opération (actives et inactives) de la mutuelle
     * GET /api/v1/mutuelle/comptabilite/natures
     */
    @GetMapping("/natures")
    public ResponseEntity<Map<String, Object>> listerNatures() {
        try {
            UUID mutuelleId = getCurrentMutuelleId();
            List<NatureOperationDTO> natures = comptabiliteService.listerToutesNatures(mutuelleId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", natures);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération des natures");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Lister les natures par sens (RECETTE ou DEPENSE) de la mutuelle
     * GET /api/v1/mutuelle/comptabilite/natures/sens?type=RECETTE
     */
    @GetMapping("/natures/sens")
    public ResponseEntity<Map<String, Object>> listerNaturesParSens(
            @RequestParam SensOperation type) {
        try {
            UUID mutuelleId = getCurrentMutuelleId();
            List<NatureOperationDTO> natures = comptabiliteService.listerNaturesParSens(mutuelleId, type);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", natures);
            response.put("sens", type.name());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération des natures");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Récupérer une nature par ID
     * GET /api/v1/mutuelle/comptabilite/natures/{natureId}
     */
    @GetMapping("/natures/{natureId}")
    public ResponseEntity<Map<String, Object>> obtenirNature(@PathVariable Long natureId) {
        try {
            NatureOperationDTO nature = comptabiliteService.obtenirNature(natureId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", nature);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Nature non trouvée");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération de la nature");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Créer une nouvelle nature d'opération
     * POST /api/v1/mutuelle/comptabilite/natures
     */
    @PostMapping("/natures")
    public ResponseEntity<Map<String, Object>> creerNature(
            @Valid @RequestBody NatureOperationRequest request) {
        try {
            UUID mutuelleId = getCurrentMutuelleId();
            NatureOperationDTO nature = comptabiliteService.creerNature(
                    mutuelleId,
                    request.getCode(),
                    request.getIntitule(),
                    request.getSens());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Nature d'opération créée avec succès");
            response.put("data", nature);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la création de la nature");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Modifier une nature d'opération (intitule et description)
     * PUT /api/v1/mutuelle/comptabilite/natures/{natureId}
     */
    @PutMapping("/natures/{natureId}")
    public ResponseEntity<Map<String, Object>> modifierNature(
            @PathVariable Long natureId,
            @Valid @RequestBody NatureOperationUpdateRequest request) {
        try {
            NatureOperationDTO nature = comptabiliteService.modifierNature(natureId, request);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Nature d'opération modifiée avec succès");
            response.put("data", nature);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la modification de la nature");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Désactiver une nature d'opération (soft delete)
     * DELETE /api/v1/mutuelle/comptabilite/natures/{natureId}
     */
    @DeleteMapping("/natures/{natureId}")
    public ResponseEntity<Map<String, Object>> desactiverNature(@PathVariable Long natureId) {
        try {
            NatureOperationDTO nature = comptabiliteService.desactiverNature(natureId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Nature d'opération désactivée avec succès");
            response.put("data", nature);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Nature non trouvée");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la désactivation de la nature");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Basculer le statut d'une nature (activer/désactiver)
     * PUT /api/v1/mutuelle/comptabilite/natures/{natureId}/toggle
     */
    @PutMapping("/natures/{natureId}/toggle")
    public ResponseEntity<Map<String, Object>> toggleNature(@PathVariable Long natureId) {
        try {
            NatureOperationDTO nature = comptabiliteService.toggleNature(natureId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Statut de la nature d'opération basculé: estActif=" + nature.getEstActif());
            response.put("data", nature);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Nature non trouvée");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors du basculement du statut de la nature");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * ============ STATISTIQUES ============
     */

    /**
     * Obtenir les statistiques comptables (totaux, solde, comptages)
     * GET /api/v1/mutuelle/comptabilite/statistiques
     */
    @GetMapping("/statistiques")
    public ResponseEntity<Map<String, Object>> obtenirStatistiques() {
        try {
            UUID mutuelleId = getCurrentMutuelleId();
            StatistiquesComptabiliteDTO statistiques = comptabiliteService.obtenirStatistiques(mutuelleId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", statistiques);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération des statistiques");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * ============ EXPORT ============
     */

    /**
     * Exporter les opérations en format Excel
     * GET
     * /api/v1/mutuelle/comptabilite/export/operations?type=ALL&dateDebut=2026-03-01&dateFin=2026-03-31
     * 
     * Paramètres:
     * - type: ALL (toutes les opérations), RECETTE, ou DEPENSE (défaut: ALL)
     * - dateDebut: Date de début optionnelle
     * - dateFin: Date de fin optionnelle
     */
    @GetMapping("/export/operations")
    public ResponseEntity<byte[]> exporterOperationsEnExcel(
            @RequestParam(defaultValue = "ALL") String type,
            @RequestParam(required = false) LocalDate dateDebut,
            @RequestParam(required = false) LocalDate dateFin) {
        try {
            UUID mutuelleId = getCurrentMutuelleId();

            SensOperation sensFilter = null;
            if (!type.equals("ALL")) {
                try {
                    sensFilter = SensOperation.valueOf(type);
                } catch (IllegalArgumentException e) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body("Type invalide. Utilisez: ALL, RECETTE, ou DEPENSE".getBytes());
                }
            }

            byte[] excelBytes = comptabiliteService.exporterOperationsEnExcel(
                    mutuelleId, sensFilter, dateDebut, dateFin);

            return ResponseEntity.ok()
                    .header("Content-Disposition",
                            "attachment; filename=\"operations_" + System.currentTimeMillis() + ".xlsx\"")
                    .header("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                    .body(excelBytes);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(("Erreur: " + e.getMessage()).getBytes());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(("Erreur lors de l'export des opérations: " + e.getMessage()).getBytes());
        }
    }
}
