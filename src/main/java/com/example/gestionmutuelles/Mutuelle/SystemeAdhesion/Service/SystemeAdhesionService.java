package com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Service;

import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Entity.SystemeAdhesion;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.DTO.SystemeAdhesionCreateDTO;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.DTO.SystemeAdhesionDTO;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.DTO.SystemeAdhesionUpdateDTO;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Repository.SystemeAdhesionRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service pour la gestion des systèmes d'adhésion des mutuelles
 * Génère automatiquement les codes au format SYS-001, SYS-002, etc.
 */
@Service
@Transactional
public class SystemeAdhesionService {

    private final SystemeAdhesionRepository systemeAdhesionRepository;
    private final MutuelleRepository mutuelleRepository;

    public SystemeAdhesionService(SystemeAdhesionRepository systemeAdhesionRepository,
            MutuelleRepository mutuelleRepository) {
        this.systemeAdhesionRepository = systemeAdhesionRepository;
        this.mutuelleRepository = mutuelleRepository;
    }

    /**
     * Crée un nouveau système d'adhésion avec code auto-généré
     */
    public SystemeAdhesionDTO creerSystemeAdhesion(SystemeAdhesionCreateDTO dto) {
        // Vérifier que la mutuelle existe
        Mutuelle mutuelle = mutuelleRepository.findById(dto.getMutuelleId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Mutuelle non trouvée avec l'ID : " + dto.getMutuelleId()));

        // Générer le code automatiquement
        String code = genererProchainCode(dto.getMutuelleId());

        // Créer l'entité
        SystemeAdhesion systeme = new SystemeAdhesion();
        systeme.setCode(code);
        systeme.setLibelle(dto.getLibelle());
        systeme.setDescription(dto.getDescription());
        systeme.setMontantAdhesion(dto.getMontantAdhesion());

        // Récupérer automatiquement le montant de cotisation depuis la mutuelle
        // Si besoin de revenir à la saisie manuelle, utiliser:
        // dto.getMontantCotisation()
        systeme.setMontantCotisation(mutuelle.getMontantCotisation());

        systeme.setCoutPersonneSupplementaire(dto.getCoutPersonneSupplementaire());
        systeme.setNombreMaxMembres(dto.getNombreMaxMembres());
        systeme.setStatut(dto.getStatut());
        systeme.setMutuelle(mutuelle);

        // Sauvegarder
        SystemeAdhesion savedSysteme = systemeAdhesionRepository.save(systeme);

        return mapToDTO(savedSysteme);
    }

    /**
     * Récupère un système d'adhésion par son ID
     */
    @Transactional(readOnly = true)
    public SystemeAdhesionDTO getSystemeAdhesionById(UUID id) {
        SystemeAdhesion systeme = systemeAdhesionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Système d'adhésion non trouvé avec l'ID : " + id));

        return mapToDTO(systeme);
    }

    /**
     * Liste tous les systèmes d'adhésion d'une mutuelle avec pagination
     * 
     * @param statut Filtre optionnel par statut (ACTIF ou INACTIF)
     */
    @Transactional(readOnly = true)
    public Page<SystemeAdhesionDTO> listerSystemesParMutuelle(UUID mutuelleId, String statut, Pageable pageable) {
        // Vérifier que la mutuelle existe
        if (!mutuelleRepository.existsById(mutuelleId)) {
            throw new ResourceNotFoundException("Mutuelle non trouvée avec l'ID : " + mutuelleId);
        }

        // Appliquer le filtre par statut si fourni
        if (statut != null && !statut.isEmpty()) {
            return systemeAdhesionRepository.findByMutuelleIdAndStatut(mutuelleId, statut, pageable)
                    .map(this::mapToDTO);
        }

        return systemeAdhesionRepository.findByMutuelleId(mutuelleId, pageable)
                .map(this::mapToDTO);
    }

    /**
     * Met à jour un système d'adhésion (le code ne peut pas être modifié)
     */
    public SystemeAdhesionDTO mettreAJourSystemeAdhesion(UUID id, SystemeAdhesionUpdateDTO dto) {
        SystemeAdhesion systeme = systemeAdhesionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Système d'adhésion non trouvé avec l'ID : " + id));

        // Mettre à jour les champs (le code reste inchangé)
        if (dto.getLibelle() != null) {
            systeme.setLibelle(dto.getLibelle());
        }
        if (dto.getDescription() != null) {
            systeme.setDescription(dto.getDescription());
        }
        if (dto.getMontantAdhesion() != null) {
            systeme.setMontantAdhesion(dto.getMontantAdhesion());
        }

        // COMMENTÉ: Le montant de cotisation est maintenant synchronisé avec la
        // mutuelle
        // Si besoin de revenir à la saisie manuelle, décommenter les lignes suivantes
        // if (dto.getMontantCotisation() != null) {
        // systeme.setMontantCotisation(dto.getMontantCotisation());
        // }

        // Récupérer le montant de cotisation depuis la mutuelle pour synchronisation
        systeme.setMontantCotisation(systeme.getMutuelle().getMontantCotisation());

        if (dto.getCoutPersonneSupplementaire() != null) {
            systeme.setCoutPersonneSupplementaire(dto.getCoutPersonneSupplementaire());
        }
        if (dto.getNombreMaxMembres() != null) {
            systeme.setNombreMaxMembres(dto.getNombreMaxMembres());
        }
        if (dto.getStatut() != null) {
            systeme.setStatut(dto.getStatut());
        }

        SystemeAdhesion updatedSysteme = systemeAdhesionRepository.save(systeme);
        return mapToDTO(updatedSysteme);
    }

    /**
     * Supprime un système d'adhésion (suppression logique - mise à INACTIF)
     */
    public void supprimerSystemeAdhesion(UUID id) {
        SystemeAdhesion systeme = systemeAdhesionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Système d'adhésion non trouvé avec l'ID : " + id));

        // Suppression logique : mise à jour du statut à INACTIF
        systeme.setStatut("INACTIF");
        systemeAdhesionRepository.save(systeme);
    }

    /**
     * Génère le prochain code pour une mutuelle donnée
     * Format: SYS-001, SYS-002, SYS-003, etc.
     */
    private String genererProchainCode(UUID mutuelleId) {
        // Récupérer le dernier code pour cette mutuelle
        List<SystemeAdhesion> dernierSysteme = systemeAdhesionRepository
                .findLastCodeByMutuelleId(mutuelleId, PageRequest.of(0, 1));

        int prochainNumero = 1;

        if (!dernierSysteme.isEmpty()) {
            String dernierCode = dernierSysteme.get(0).getCode();
            // Extraire le numéro du code (ex: "SYS-005" -> 5)
            String numeroStr = dernierCode.substring(4); // Après "SYS-"
            prochainNumero = Integer.parseInt(numeroStr) + 1;
        }

        // Formater avec 3 chiffres (ex: 1 -> "001")
        return String.format("SYS-%03d", prochainNumero);
    }

    /**
     * Convertit une entité en DTO
     */
    private SystemeAdhesionDTO mapToDTO(SystemeAdhesion systeme) {
        SystemeAdhesionDTO dto = new SystemeAdhesionDTO();
        dto.setId(systeme.getId());
        dto.setCode(systeme.getCode());
        dto.setLibelle(systeme.getLibelle());
        dto.setDescription(systeme.getDescription());
        dto.setMontantAdhesion(systeme.getMontantAdhesion());
        dto.setMontantCotisation(systeme.getMontantCotisation());
        dto.setCoutPersonneSupplementaire(systeme.getCoutPersonneSupplementaire());
        dto.setNombreMaxMembres(systeme.getNombreMaxMembres());
        dto.setStatut(systeme.getStatut());
        dto.setMutuelleId(systeme.getMutuelle().getId());
        dto.setMutuelleDenomination(systeme.getMutuelle().getNom());
        dto.setCreatedAt(systeme.getCreatedAt());
        dto.setUpdatedAt(systeme.getUpdatedAt());
        return dto;
    }
}
