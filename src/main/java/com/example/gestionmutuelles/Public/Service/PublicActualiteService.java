package com.example.gestionmutuelles.Public.Service;

import com.example.gestionmutuelles.Entity.Actualite;
import com.example.gestionmutuelles.Enum.StatutActualite;
import com.example.gestionmutuelles.Mutuelle.Actualite.repository.ActualiteRepository;
import com.example.gestionmutuelles.Public.DTO.PublicActualiteDTO;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service pour les actualités publiques
 * Affiche uniquement les actualités avec statut PUBLIE
 */
@Service
@Transactional(readOnly = true)
public class PublicActualiteService {

    private final ActualiteRepository actualiteRepository;

    @Value("${app.base-url}")
    private String baseUrl;

    public PublicActualiteService(ActualiteRepository actualiteRepository) {
        this.actualiteRepository = actualiteRepository;
    }

    /**
     * Liste toutes les actualités publiées (toutes mutuelles confondues)
     * dont la date de validité n'est pas dépassée.
     * Si aucune actualité n'est trouvée dans la plage de dates valides,
     * retourne les 5 actualités publiées les plus récentes sans considération de date.
     */
    public Page<PublicActualiteDTO> getAllActualitesPubliees(Pageable pageable) {
        LocalDate today = LocalDate.now();
        Page<Actualite> actualites = actualiteRepository.findByStatutAndValidDate(
                StatutActualite.PUBLIE,
                today,
                pageable);
        
        // Si aucune actualité trouvée dans la plage de dates valides, fallback aux 5 les plus récentes
        if (actualites.isEmpty()) {
            List<Actualite> fallbackActualites = actualiteRepository.findTop5PublishedActualites(StatutActualite.PUBLIE);
            List<PublicActualiteDTO> dtoList = fallbackActualites.stream()
                    .map(this::mapToDTO)
                    .collect(Collectors.toList());
            
            // Créer une Page à partir de la liste de fallback
            return new PageImpl<>(dtoList, pageable, dtoList.size());
        }
        
        return actualites.map(this::mapToDTO);
    }

    /**
     * Liste les actualités publiées d'une mutuelle spécifique
     * dont la date de validité n'est pas dépassée
     */
    public Page<PublicActualiteDTO> getActualitesByMutuelle(UUID mutuelleId, Pageable pageable) {
        LocalDate today = LocalDate.now();
        Page<Actualite> actualites = actualiteRepository.findByMutuelleIdAndStatutAndValidDate(
                mutuelleId,
                StatutActualite.PUBLIE,
                today,
                pageable);
        return actualites.map(this::mapToDTO);
    }

    /**
     * Récupère une actualité publiée par son ID
     */
    public PublicActualiteDTO getActualiteById(UUID id) {
        Actualite actualite = actualiteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Actualité non trouvée"));

        // Vérifier que l'actualité est publiée
        if (actualite.getStatut() != StatutActualite.PUBLIE) {
            throw new ResourceNotFoundException("Cette actualité n'est pas accessible publiquement");
        }

        return mapToDTO(actualite);
    }

    /**
     * Convertit une entité Actualite en PublicActualiteDTO
     */
    private PublicActualiteDTO mapToDTO(Actualite actualite) {
        PublicActualiteDTO dto = new PublicActualiteDTO();
        dto.setId(actualite.getId());
        dto.setTitre(actualite.getTitre());
        dto.setContenu(actualite.getDescription());
        dto.setStatut(actualite.getStatut());
        dto.setDatePublication(actualite.getUpdatedAt()); // Date de dernière modification = date de publication
        dto.setCreatedAt(actualite.getCreatedAt());

        // Construire l'URL complète de l'image
        if (actualite.getImage() != null && !actualite.getImage().isEmpty()) {
            String imageUrl = baseUrl + "/uploads/actualites/" + actualite.getImage();
            dto.setImage(imageUrl);
        }

        // Informations de la mutuelle
        if (actualite.getMutuelle() != null) {
            dto.setMutuelleId(actualite.getMutuelle().getId());
            dto.setMutuelleNom(actualite.getMutuelle().getNom());
            dto.setMutuelleCode(actualite.getMutuelle().getCode());
        }

        return dto;
    }
}
