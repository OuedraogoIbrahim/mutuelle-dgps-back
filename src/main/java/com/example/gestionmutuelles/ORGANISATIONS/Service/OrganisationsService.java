package com.example.gestionmutuelles.ORGANISATIONS.Service;

import com.example.gestionmutuelles.Entity.Federation;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Entity.Pack;
import com.example.gestionmutuelles.Entity.Union;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Repository.FederationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.Repository.UnionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.Repository.CotisationRepository;
import com.example.gestionmutuelles.Mutuelle.Adherent.Repository.AdherentRepository;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.Repository.PersonneAChargeRepository;
import com.example.gestionmutuelles.Mutuelle.Pack.repository.PackRepository;
import com.example.gestionmutuelles.Mutuelle.CentreSante.Repository.MutuelleCentreSanteRepository;
import com.example.gestionmutuelles.ORGANISATIONS.DTO.MutuelleDetailDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrganisationsService {

    private final MutuelleRepository mutuelleRepository;
    private final UnionRepository unionRepository;
    private final FederationRepository federationRepository;
    private final AdherentRepository adherentRepository;
    private final PersonneAChargeRepository personneAChargeRepository;
    private final CotisationRepository cotisationRepository;
    private final PackRepository packRepository;
    private final MutuelleCentreSanteRepository mutuelleCentreSanteRepository;

    public OrganisationsService(MutuelleRepository mutuelleRepository,
            UnionRepository unionRepository,
            FederationRepository federationRepository,
            AdherentRepository adherentRepository,
            PersonneAChargeRepository personneAChargeRepository,
            CotisationRepository cotisationRepository,
            PackRepository packRepository,
            MutuelleCentreSanteRepository mutuelleCentreSanteRepository) {
        this.mutuelleRepository = mutuelleRepository;
        this.unionRepository = unionRepository;
        this.federationRepository = federationRepository;
        this.adherentRepository = adherentRepository;
        this.personneAChargeRepository = personneAChargeRepository;
        this.cotisationRepository = cotisationRepository;
        this.packRepository = packRepository;
        this.mutuelleCentreSanteRepository = mutuelleCentreSanteRepository;
    }

    /**
     * Récupère les mutuelles rattachées à une fédération, union ou structure
     * d'appui selon le rôle de l'utilisateur connecté, avec filtrage optionnel
     */
    @Transactional(readOnly = true)
    public List<Mutuelle> getMutuellespourOrganisation(User user, String nom, String abbreviation) {
        String roleName = user.getRole() != null ? user.getRole().getNom() : null;

        List<Mutuelle> mutuelles = new ArrayList<>();

        if ("UTILISATEUR_FEDERATION".equals(roleName)) {
            mutuelles = getMutuellespourFederation(user.getFederationId());
        } else if ("UTILISATEUR_UNION".equals(roleName)) {
            mutuelles = getMutuellespourUnion(user.getUnionId());
        } else if ("UTILISATEUR_STRUCTURE_APPUI".equals(roleName)) {
            mutuelles = getMutuellespourStructureAppui(user.getStructureAppuiId());
        }

        // Appliquer les filtres optionnels
        return filtrerMutuelles(mutuelles, nom, abbreviation);
    }

    /**
     * Récupère les mutuelles d'une fédération
     * Logique: Fédération -> Unions -> Mutuelles
     */
    private List<Mutuelle> getMutuellespourFederation(UUID federationId) {
        if (federationId == null) {
            return new ArrayList<>();
        }

        // 1. Récupérer toutes les unions de la fédération
        List<Union> unions = unionRepository.findByFederationId(federationId);

        if (unions.isEmpty()) {
            return new ArrayList<>();
        }

        // 2. Récupérer les IDs des unions
        List<UUID> unionIds = unions.stream()
                .map(Union::getId)
                .collect(Collectors.toList());

        // 3. Récupérer toutes les mutuelles pour ces unions
        return mutuelleRepository.findByUnionIdIn(unionIds);
    }

    /**
     * Récupère les mutuelles d'une union
     * Logique: Union -> Mutuelles
     */
    private List<Mutuelle> getMutuellespourUnion(UUID unionId) {
        if (unionId == null) {
            return new ArrayList<>();
        }

        return mutuelleRepository.findByUnionId(unionId);
    }

    /**
     * Récupère les mutuelles d'une structure d'appui
     * Logique: StructureAccompagnement -> Mutuelles
     */
    private List<Mutuelle> getMutuellespourStructureAppui(UUID structureAppuiId) {
        if (structureAppuiId == null) {
            return new ArrayList<>();
        }

        return mutuelleRepository.findByStructureAccompagnementId(structureAppuiId);
    }

    /**
     * Récupère une mutuelle par ID
     */
    @Transactional(readOnly = true)
    public Mutuelle getMutuelleById(UUID id) {
        return mutuelleRepository.findById(id).orElse(null);
    }

    /**
     * Récupère les détails complets d'une mutuelle avec statistiques
     * 
     * Inclut:
     * - Infos de base de la mutuelle
     * - Total adhérents
     * - Total personnes à charge
     * - Total bénéficiaires (adhérents + personnes à charge)
     * - Total bénéficiaires avec cotisations à jour
     * - Liste des packs
     * - Total packs
     * - Total centres de santé associés
     */
    @Transactional(readOnly = true)
    public MutuelleDetailDTO getMutuelleDetail(UUID mutuelleId) {
        Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId).orElse(null);

        if (mutuelle == null) {
            return null;
        }

        MutuelleDetailDTO dto = new MutuelleDetailDTO();

        // Informations de base
        dto.setId(mutuelle.getId());
        dto.setCode(mutuelle.getCode());
        dto.setNom(mutuelle.getNom());
        dto.setAbbreviation(mutuelle.getAbbreviation());
        dto.setMail(mutuelle.getMail());
        dto.setAdresse(mutuelle.getAdresse());
        dto.setTelephone(mutuelle.getTelephone());
        dto.setSiteWeb(mutuelle.getSiteWeb());
        dto.setType(mutuelle.getType() != null ? mutuelle.getType().name() : null);
        dto.setCategorie(mutuelle.getCategorie());
        dto.setMontantCotisation(mutuelle.getMontantCotisation());
        dto.setDureeObservationMois(mutuelle.getDureeObservationMois());
        dto.setStatut(mutuelle.getStatut() != null ? mutuelle.getStatut().name() : null);
        dto.setEstAgreee(mutuelle.getEstAgreee());

        // Récupérer les noms des régions/provinces/communes
        if (mutuelle.getRegion() != null) {
            dto.setRegionNom(mutuelle.getRegion().getNom());
        }
        if (mutuelle.getProvince() != null) {
            dto.setProvinceName(mutuelle.getProvince().getNom());
        }
        if (mutuelle.getCommune() != null) {
            dto.setCommuneName(mutuelle.getCommune().getNom());
        }

        // Statistiques
        // 1. Total adhérents
        Long totalAdherents = adherentRepository.countByMutuelleId(mutuelleId);
        dto.setTotalAdherents(totalAdherents != null ? totalAdherents : 0L);

        // 2. Total personnes à charge
        Long totalPersonnesACharge = personneAChargeRepository.countByMutuelleId(mutuelleId);
        dto.setTotalPersonnesACharge(totalPersonnesACharge != null ? totalPersonnesACharge : 0L);

        // 3. Total bénéficiaires (adhérents + personnes à charge)
        Long totalBeneficiaires = (totalAdherents != null ? totalAdherents : 0L)
                + (totalPersonnesACharge != null ? totalPersonnesACharge : 0L);
        dto.setTotalBeneficiaires(totalBeneficiaires);

        // 4. Total bénéficiaires avec cotisations à jour
        // Récupère les adhérents + personnes à charge avec couverture active
        // (dateDebutSoins <= maintenant)
        java.time.LocalDateTime maintenant = java.time.LocalDateTime.now();
        Long totalAdherentsAJour = cotisationRepository.countAdherentsWithValidCotisation(mutuelleId, maintenant);
        Long totalPersonnesAChargeAJour = cotisationRepository.countPersonnesAChargeWithValidCotisation(mutuelleId,
                maintenant);
        Long totalBeneficiairesAJour = (totalAdherentsAJour != null ? totalAdherentsAJour : 0L)
                + (totalPersonnesAChargeAJour != null ? totalPersonnesAChargeAJour : 0L);
        dto.setTotalBeneficiairesAJour(totalBeneficiairesAJour);

        // 5. Récupérer les packs de la mutuelle
        java.util.List<Pack> packs = packRepository.findPackListByMutuelleId(mutuelleId);
        dto.setPacks(packs);

        // 6. Total des packs
        dto.setTotalPacks(packs != null ? (long) packs.size() : 0L);

        // 7. Total centres de santé
        Long totalCentresSante = mutuelleCentreSanteRepository.countByMutuelleId(mutuelleId);
        dto.setTotalCentresSante(totalCentresSante != null ? totalCentresSante : 0L);

        return dto;
    }

    /**
     * Filtre les mutuelles par nom et/ou abbreviation
     * Recherche non-sensible à la casse et partielle
     */
    private List<Mutuelle> filtrerMutuelles(List<Mutuelle> mutuelles, String nom, String abbreviation) {
        if (mutuelles == null || mutuelles.isEmpty()) {
            return mutuelles;
        }

        return mutuelles.stream()
                .filter(m -> {
                    boolean nomMatch = true;
                    boolean abbrevMatch = true;

                    // Filtrer par nom si fourni
                    if (nom != null && !nom.trim().isEmpty()) {
                        nomMatch = m.getNom() != null
                                && m.getNom().toLowerCase().contains(nom.toLowerCase());
                    }

                    // Filtrer par abbreviation si fourni
                    if (abbreviation != null && !abbreviation.trim().isEmpty()) {
                        abbrevMatch = m.getAbbreviation() != null
                                && m.getAbbreviation().toLowerCase().contains(abbreviation.toLowerCase());
                    }

                    return nomMatch && abbrevMatch;
                })
                .collect(Collectors.toList());
    }
}
