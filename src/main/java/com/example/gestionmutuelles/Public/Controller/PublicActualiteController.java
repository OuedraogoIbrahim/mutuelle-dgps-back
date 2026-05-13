package com.example.gestionmutuelles.Public.Controller;

import com.example.gestionmutuelles.Public.DTO.PublicActualiteDTO;
import com.example.gestionmutuelles.Public.Service.PublicActualiteService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Contrôleur public pour les actualités
 * Accessible sans authentification - Affiche uniquement les actualités publiées
 */
@RestController
@RequestMapping("/api/public/actualites")
public class PublicActualiteController {

    private final PublicActualiteService actualiteService;

    public PublicActualiteController(PublicActualiteService actualiteService) {
        this.actualiteService = actualiteService;
    }

    /**
     * Liste toutes les actualités publiées (toutes mutuelles confondues)
     * 
     * @param page Numéro de la page (défaut: 0)
     * @param size Nombre d'éléments par page (défaut: 10)
     * @return Page d'actualités publiées, triées par date de publication décroissante
     */
    @GetMapping
    public ResponseEntity<Page<PublicActualiteDTO>> getAllActualites(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("updatedAt").descending());
        Page<PublicActualiteDTO> actualites = actualiteService.getAllActualitesPubliees(pageable);
        
        return ResponseEntity.ok(actualites);
    }

    /**
     * Récupère une actualité publiée par son ID
     * 
     * @param id ID de l'actualité
     * @return Détails de l'actualité
     */
    @GetMapping("/{id}")
    public ResponseEntity<PublicActualiteDTO> getActualiteById(@PathVariable UUID id) {
        PublicActualiteDTO actualite = actualiteService.getActualiteById(id);
        return ResponseEntity.ok(actualite);
    }

    /**
     * Liste les actualités publiées d'une mutuelle spécifique
     * 
     * @param mutuelleId ID de la mutuelle
     * @param page Numéro de la page (défaut: 0)
     * @param size Nombre d'éléments par page (défaut: 10)
     * @return Page d'actualités publiées de la mutuelle, triées par date décroissante
     */
    @GetMapping("/mutuelle/{mutuelleId}")
    public ResponseEntity<Page<PublicActualiteDTO>> getActualitesByMutuelle(
            @PathVariable UUID mutuelleId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("updatedAt").descending());
        Page<PublicActualiteDTO> actualites = actualiteService.getActualitesByMutuelle(mutuelleId, pageable);
        
        return ResponseEntity.ok(actualites);
    }
}
