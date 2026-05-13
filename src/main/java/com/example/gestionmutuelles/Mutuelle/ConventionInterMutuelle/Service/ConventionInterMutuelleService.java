package com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.Service;

import com.example.gestionmutuelles.Entity.InterMutualite;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Entity.Convention;
import com.example.gestionmutuelles.Enum.StatutConvention;
import com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.DTO.ConventionInterMutuelleCreateRequest;
import com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.DTO.ConventionInterMutuelleCreateResponse;
import com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.DTO.ConventionInterMutuelleDTO;
import com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.DTO.ConventionInterMutuelleUpdateRequest;
import com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.DTO.CentresParMutuelleParteInfo;
import com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.DTO.CentreSanteParteInfo;
import com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.Repository.InterMutualiteRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Mutuelle.Convention.Repository.ConventionRepository;
import com.example.gestionmutuelles.Mutuelle.Convention.Repository.ConventionCentreSanteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service pour gérer les conventions inter-mutuelles
 */
@Service
@Transactional
public class ConventionInterMutuelleService {

    private final InterMutualiteRepository interMutualiteRepository;
    private final MutuelleRepository mutuelleRepository;
    private final ConventionRepository conventionRepository;
    private final ConventionCentreSanteRepository conventionCentreSanteRepository;

    public ConventionInterMutuelleService(InterMutualiteRepository interMutualiteRepository,
            MutuelleRepository mutuelleRepository,
            ConventionRepository conventionRepository,
            ConventionCentreSanteRepository conventionCentreSanteRepository) {
        this.interMutualiteRepository = interMutualiteRepository;
        this.mutuelleRepository = mutuelleRepository;
        this.conventionRepository = conventionRepository;
        this.conventionCentreSanteRepository = conventionCentreSanteRepository;
    }

    /**
     * Créer des conventions avec plusieurs mutuelles en batch
     * Retourne un rapport avec les succès et les échecs
     */
    public ConventionInterMutuelleCreateResponse creerConventionsMultiples(
            UUID mutuelleCreatrice,
            ConventionInterMutuelleCreateRequest request) {

        // Récupérer la mutuelle créatrice
        Mutuelle createur = mutuelleRepository.findById(mutuelleCreatrice)
                .orElseThrow(() -> new IllegalArgumentException("Mutuelle créatrice non trouvée"));

        List<ConventionInterMutuelleCreateResponse.ConventionSuccess> successes = new ArrayList<>();
        List<ConventionInterMutuelleCreateResponse.ConventionFailure> failures = new ArrayList<>();

        // Traiter chaque mutuelle
        for (UUID mutuellePartenaire : request.getMutuelleIds()) {
            try {
                // Vérifier que la mutuelle partenaire existe
                Mutuelle partenaire = mutuelleRepository.findById(mutuellePartenaire)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Mutuelle partenaire " + mutuellePartenaire + " non trouvée"));

                // Vérifier qu'il n'existe pas de convention ACTIVE avec cette mutuelle
                if (interMutualiteRepository.existsActiveConvention(mutuelleCreatrice, mutuellePartenaire)) {
                    failures.add(new ConventionInterMutuelleCreateResponse.ConventionFailure(
                            mutuellePartenaire,
                            "Une convention active existe déjà avec cette mutuelle"));
                    continue;
                }

                // Créer la convention
                InterMutualite convention = new InterMutualite(createur, partenaire, request.getDateSignature());
                InterMutualite saved = interMutualiteRepository.save(convention);

                successes.add(new ConventionInterMutuelleCreateResponse.ConventionSuccess(
                        saved.getId(),
                        mutuellePartenaire));

            } catch (IllegalArgumentException e) {
                failures.add(new ConventionInterMutuelleCreateResponse.ConventionFailure(
                        mutuellePartenaire,
                        e.getMessage()));
            }
        }

        return new ConventionInterMutuelleCreateResponse(successes, failures);
    }

    /**
     * Obtenir une convention par ID
     */
    public ConventionInterMutuelleDTO obtenirConvention(UUID conventionId, UUID mutuelleActuelle) {
        InterMutualite convention = interMutualiteRepository.findByIdWithMutuelles(conventionId)
                .orElseThrow(() -> new IllegalArgumentException("Convention non trouvée"));

        return mapToDTO(convention, mutuelleActuelle);
    }

    /**
     * Lister les conventions d'une mutuelle avec pagination
     */
    public Page<ConventionInterMutuelleDTO> listerConventions(UUID mutuelleId, Pageable pageable) {
        Page<InterMutualite> page = interMutualiteRepository.findByMutuelleId(mutuelleId, pageable);

        List<ConventionInterMutuelleDTO> dtos = page.getContent().stream()
                .map(convention -> mapToDTO(convention, mutuelleId))
                .collect(Collectors.toList());

        return new PageImpl<>(dtos, pageable, page.getTotalElements());
    }

    /**
     * Modifier une convention (seul le créateur peut le faire)
     */
    public ConventionInterMutuelleDTO modifierConvention(UUID conventionId, UUID mutuelleActuelle,
            ConventionInterMutuelleUpdateRequest request) {
        InterMutualite convention = interMutualiteRepository.findByIdWithMutuelles(conventionId)
                .orElseThrow(() -> new IllegalArgumentException("Convention non trouvée"));

        // Vérifier que l'utilisateur courant est le créateur
        if (!convention.getMutuelle1().getId().equals(mutuelleActuelle)) {
            throw new IllegalArgumentException("Seul le créateur de la convention peut la modifier");
        }

        convention.setDateSignature(request.getDateSignature());
        InterMutualite saved = interMutualiteRepository.save(convention);

        return mapToDTO(saved, mutuelleActuelle);
    }

    /**
     * Toggle le statut d'une convention (ACTIVE <-> INACTIVE)
     * Les deux parties peuvent le faire
     * Lors du passage à ACTIVE, vérifie qu'une convention active existe pas déjà
     */
    public ConventionInterMutuelleDTO toggleStatutConvention(UUID conventionId, UUID mutuelleActuelle) {
        InterMutualite convention = interMutualiteRepository.findByIdWithMutuelles(conventionId)
                .orElseThrow(() -> new IllegalArgumentException("Convention non trouvée"));

        // Vérifier que l'utilisateur est l'une des deux parties
        UUID mutuelle1Id = convention.getMutuelle1().getId();
        UUID mutuelle2Id = convention.getMutuelle2().getId();

        if (!mutuelle1Id.equals(mutuelleActuelle) && !mutuelle2Id.equals(mutuelleActuelle)) {
            throw new IllegalArgumentException("Vous n'êtes pas partie à cette convention");
        }

        // Si on veut passer à ACTIVE, vérifier qu'il n'existe pas d'autre convention
        // ACTIVE
        if (convention.getStatut() == StatutConvention.INACTIVE) {
            // Chercher une autre convention ACTIVE entre les 2 mutuelles
            if (interMutualiteRepository.existsActiveConvention(mutuelle1Id, mutuelle2Id)) {
                throw new IllegalArgumentException(
                        "Une convention active existe déjà entre ces deux mutuelles");
            }
        }

        // Toggle le statut
        if (convention.getStatut() == StatutConvention.ACTIVE) {
            convention.setStatut(StatutConvention.INACTIVE);
        } else {
            convention.setStatut(StatutConvention.ACTIVE);
        }

        InterMutualite saved = interMutualiteRepository.save(convention);
        return mapToDTO(saved, mutuelleActuelle);
    }

    /**
     * Mapper une entité InterMutualite vers un DTO
     * Inclus le flag canModify basé sur l'utilisateur courant
     */
    private ConventionInterMutuelleDTO mapToDTO(InterMutualite convention, UUID mutuelleActuelle) {
        UUID mutuelle1Id = convention.getMutuelle1().getId();
        boolean canModify = mutuelle1Id.equals(mutuelleActuelle); // Seul le créateur peut modifier

        return new ConventionInterMutuelleDTO(
                convention.getId(),
                convention.getMutuelle1().getId(),
                convention.getMutuelle1().getNom(),
                convention.getMutuelle2().getId(),
                convention.getMutuelle2().getNom(),
                convention.getDateSignature(),
                convention.getStatut(),
                mutuelle1Id, // Le créateur est toujours mutuelle1
                canModify,
                convention.getCreatedAt(),
                convention.getUpdatedAt());
    }

    /**
     * Récupère tous les centres de santé des mutuelles avec lesquelles on a une
     * convention intermutuelle active
     * Retourne la liste groupée par mutuelle partenaire
     */
    public List<CentresParMutuelleParteInfo> obtenirCentresDesMutuelsPartners(UUID mutuelleActuelle) {
        // 1. Récupérer toutes les conventions intermutuelle actives
        List<InterMutualite> conventionsActives = interMutualiteRepository
                .findActiveConventionsByMutuelleId(mutuelleActuelle);

        // 2. Grouper par partenaire et récupérer ses centres
        List<CentresParMutuelleParteInfo> result = new ArrayList<>();

        for (InterMutualite convention : conventionsActives) {
            // Déterminer la mutuelle partenaire
            UUID partenaireId = convention.getMutuelle1().getId().equals(mutuelleActuelle)
                    ? convention.getMutuelle2().getId()
                    : convention.getMutuelle1().getId();

            String partenaireNom = convention.getMutuelle1().getId().equals(mutuelleActuelle)
                    ? convention.getMutuelle2().getNom()
                    : convention.getMutuelle1().getNom();

            // 3. Récupérer les conventions actives du partenaire
            List<Convention> conventionsPartenaire = conventionRepository
                    .findByMutuelleIdAndEstActifTrueAndDeletedAtIsNull(partenaireId);

            // 4. Pour chaque convention du partenaire, récupérer ses centres
            List<CentreSanteParteInfo> centres = new ArrayList<>();
            for (Convention conv : conventionsPartenaire) {
                var associationsConvention = conventionCentreSanteRepository.findByConventionId(conv.getId());
                for (var association : associationsConvention) {
                    centres.add(new CentreSanteParteInfo(
                            association.getCentreSante().getId(),
                            association.getCentreSante().getNom(),
                            association.getCentreSante().getCode()));
                }
            }

            // Ajouter au résultat sans doublons
            if (!centres.isEmpty()) {
                result.add(new CentresParMutuelleParteInfo(partenaireId, partenaireNom, centres));
            }
        }

        return result;
    }
}
