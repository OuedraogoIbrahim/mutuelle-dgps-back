package com.example.gestionmutuelles.Mutuelle.Localite.Service;

import com.example.gestionmutuelles.Entity.Localite;
import com.example.gestionmutuelles.Mutuelle.Localite.DTO.LocaliteCreateDTO;
import com.example.gestionmutuelles.Mutuelle.Localite.DTO.LocaliteDTO;
import com.example.gestionmutuelles.Mutuelle.Localite.DTO.LocaliteUpdateDTO;
import com.example.gestionmutuelles.Mutuelle.Localite.Repository.LocaliteRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class LocaliteService {

    private final LocaliteRepository localiteRepository;

    public LocaliteService(LocaliteRepository localiteRepository) {
        this.localiteRepository = localiteRepository;
    }

    /**
     * Crée une nouvelle localité
     */
    public LocaliteDTO creerLocalite(LocaliteCreateDTO dto) {
        // Vérifier si le code existe déjà pour cette mutuelle
        if (localiteRepository.existsByCodeAndMutuelleId(dto.getCode(), dto.getMutuelleId())) {
            throw new IllegalArgumentException(
                    "Une localité avec le code '" + dto.getCode() + "' existe déjà pour cette mutuelle");
        }

        // Vérifier si le nom existe déjà pour cette mutuelle
        if (localiteRepository.existsByNomAndMutuelleId(dto.getNom(), dto.getMutuelleId())) {
            throw new IllegalArgumentException(
                    "Une localité avec le nom '" + dto.getNom() + "' existe déjà pour cette mutuelle");
        }

        // Créer l'entité avec le code fourni
        Localite localite = new Localite(dto.getCode(), dto.getNom(), dto.getMutuelleId());
        localite = localiteRepository.save(localite);

        return new LocaliteDTO(localite);
    }

    /**
     * Liste toutes les localités d'une mutuelle avec pagination
     */
    @Transactional(readOnly = true)
    public Page<LocaliteDTO> listerLocalitesParMutuelle(UUID mutuelleId, Pageable pageable) {
        return localiteRepository.findByMutuelleId(mutuelleId, pageable)
                .map(LocaliteDTO::new);
    }

    /**
     * Récupère une localité par son ID
     */
    @Transactional(readOnly = true)
    public LocaliteDTO getLocaliteById(UUID id) {
        Localite localite = localiteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Localité non trouvée avec l'ID : " + id));
        return new LocaliteDTO(localite);
    }

    /**
     * Met à jour une localité
     */
    public LocaliteDTO mettreAJourLocalite(UUID id, LocaliteUpdateDTO dto) {
        Localite localite = localiteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Localité non trouvée avec l'ID : " + id));

        // Vérifier si le nouveau code existe déjà pour cette mutuelle (sauf pour cette
        // localité)
        if (!localite.getCode().equals(dto.getCode()) &&
                localiteRepository.existsByCodeAndMutuelleId(dto.getCode(), localite.getMutuelleId())) {
            throw new IllegalArgumentException(
                    "Une localité avec le code '" + dto.getCode() + "' existe déjà pour cette mutuelle");
        }

        // Vérifier si le nouveau nom existe déjà pour cette mutuelle (sauf pour cette
        // localité)
        if (!localite.getNom().equals(dto.getNom()) &&
                localiteRepository.existsByNomAndMutuelleId(dto.getNom(), localite.getMutuelleId())) {
            throw new IllegalArgumentException(
                    "Une localité avec le nom '" + dto.getNom() + "' existe déjà pour cette mutuelle");
        }

        localite.setCode(dto.getCode());
        localite.setNom(dto.getNom());
        localite = localiteRepository.save(localite);

        return new LocaliteDTO(localite);
    }

    /**
     * Supprime une localité après vérification des dépendances
     */
    public void supprimerLocalite(UUID id) {
        Localite localite = localiteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Localité non trouvée avec l'ID : " + id));

        // Vérifier s'il y a des adhérents liés
        long nbAdherents = localiteRepository.countAdherentsByLocaliteId(id);
        if (nbAdherents > 0) {
            throw new IllegalStateException(
                    "Impossible de supprimer cette localité : " + nbAdherents +
                            " adhérent(s) y sont encore rattaché(s). Veuillez d'abord réaffecter ou supprimer ces adhérents.");
        }

        // Vérifier s'il y a des personnes à charge liées
        long nbPersonnesACharge = localiteRepository.countPersonnesAChargeByLocaliteId(id);
        if (nbPersonnesACharge > 0) {
            throw new IllegalStateException(
                    "Impossible de supprimer cette localité : " + nbPersonnesACharge +
                            " personne(s) à charge y sont encore rattachée(s). Veuillez d'abord réaffecter ou supprimer ces personnes.");
        }

        // Aucune dépendance, on peut supprimer
        localiteRepository.delete(localite);
    }
}
