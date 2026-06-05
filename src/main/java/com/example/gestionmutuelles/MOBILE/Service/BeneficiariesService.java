package com.example.gestionmutuelles.MOBILE.Service;

import com.example.gestionmutuelles.Entity.Adherent;
import com.example.gestionmutuelles.Entity.Localite;
import com.example.gestionmutuelles.Entity.PersonneACharge;
import com.example.gestionmutuelles.Entity.Cotisation;
import com.example.gestionmutuelles.MOBILE.DTO.BeneficiaryDTO;
import com.example.gestionmutuelles.MOBILE.DTO.CreatePersonneAChargeDTO;
import com.example.gestionmutuelles.MOBILE.DTO.LocaliteDTO;
import com.example.gestionmutuelles.MOBILE.DTO.PackDTO;
import com.example.gestionmutuelles.MOBILE.DTO.CotisationHistoriqueDTO;
import com.example.gestionmutuelles.Mutuelle.Adherent.Repository.AdherentRepository;
import com.example.gestionmutuelles.Mutuelle.Localite.Repository.LocaliteRepository;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.Repository.PersonneAChargeRepository;
import com.example.gestionmutuelles.Mutuelle.Pack.repository.PackRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.Repository.CotisationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BeneficiariesService {

    @Autowired
    private AdherentRepository adherentRepository;

    @Autowired
    private PersonneAChargeRepository personneAChargeRepository;

    @Autowired
    private LocaliteRepository localiteRepository;

    @Autowired
    private CotisationRepository cotisationRepository;

    @Autowired
    private PackRepository packRepository;

    @Value("${file.storage.personnes-a-charge-dir}")
    private String uploadDir;

    /**
     * Récupère tous les bénéficiaires pour un adhérent
     * Retourne l'adhérent + toutes les personnes à charge
     * Chaque bénéficiaire inclut un champ "type" pour distinguer le type
     *
     * @param adherentId ID de l'adhérent
     * @return Liste de tous les bénéficiaires avec le champ type renseigné
     */
    public List<BeneficiaryDTO> getBeneficiariesForAdherent(UUID adherentId) {
        List<BeneficiaryDTO> beneficiaries = new ArrayList<>();
        System.out.println("🔍 getBeneficiariesForAdherent - Recherche avec adhérentId: " + adherentId);

        // Récupérer l'adhérent principal
        Adherent adherent = adherentRepository.findById(adherentId).orElse(null);
        if (adherent != null && adherent.getDeletedAt() == null) {
            System.out.println("✅ Adhérent trouvé: " + adherent.getMatricule() + " - " + adherent.getNom());
            beneficiaries.add(mapAdherentToDTO(adherent));

            // Récupérer toutes les personnes à charge (actives)
            List<PersonneACharge> personnesACharge = personneAChargeRepository
                    .findActivesByAdherentId(adherentId);

            // Mapper chaque personne à charge
            for (PersonneACharge personne : personnesACharge) {
                beneficiaries.add(mapPersonneAChargeToDTO(personne));
            }
        } else {
            System.err.println("❌ Adhérent NON TROUVÉ ou SUPPRIMÉ avec ID: " + adherentId);
        }

        return beneficiaries;
    }

    /**
     * Mappe un Adherent vers BeneficiaryDTO
     */
    private BeneficiaryDTO mapAdherentToDTO(Adherent adherent) {
        BeneficiaryDTO dto = new BeneficiaryDTO();
        dto.setType("ADHERENT");
        dto.setId(adherent.getId());
        dto.setMatricule(adherent.getMatricule());
        dto.setNom(adherent.getNom());
        dto.setPrenom(adherent.getPrenom());
        dto.setSexe(adherent.getSexe());
        dto.setDateNaissance(adherent.getDateNaissance());
        dto.setEmail(adherent.getEmail());
        dto.setTelephone(adherent.getTelephone());
        dto.setStatut(adherent.getStatut());
        dto.setPhotoUrl(adherent.getPhotoUrl());
        if (adherent.getLocalite() != null) {
            dto.setLocaliteNom(adherent.getLocalite().getNom());
        }
        dto.setLieuNaissance(adherent.getLieuNaissance());
        // Vérifier si l'adhérent est à jour de sa cotisation
        boolean estAJour = isAdherentAJourCotisation(adherent.getId());
        dto.setEstAJourCotisation(estAJour);
        dto.setProfession(adherent.getProfession());
        dto.setAdresse(adherent.getAdresse());
        dto.setVille(adherent.getVille());
        return dto;
    }

    /**
     * Mappe un PersonneACharge vers BeneficiaryDTO
     */
    private BeneficiaryDTO mapPersonneAChargeToDTO(PersonneACharge personne) {
        BeneficiaryDTO dto = new BeneficiaryDTO();
        dto.setType("PERSONNE_A_CHARGE");
        dto.setId(personne.getId());
        dto.setMatricule(personne.getMatricule());
        dto.setNom(personne.getNom());
        dto.setPrenom(personne.getPrenom());
        dto.setSexe(personne.getSexe());
        dto.setDateNaissance(personne.getDateNaissance());
        dto.setEmail(personne.getEmail());
        dto.setTelephone(personne.getTelephone());
        dto.setStatut(personne.getStatut());
        dto.setPhotoUrl(personne.getPhotoUrl());
        // Récupérer le nom de la localité
        if (personne.getVillageLocalite() != null) {
            dto.setLocaliteNom(personne.getVillageLocalite().getNom());
        }
        dto.setLieuNaissance(personne.getLieuNaissance());
        // Vérifier si la personne à charge est à jour de sa cotisation
        boolean estAJour = isPersonneAChargeAJourCotisation(personne.getId());
        dto.setEstAJourCotisation(estAJour);
        dto.setLienParente(personne.getLienParente());
        dto.setSituationMatrimoniale(personne.getSituationMatrimoniale());
        dto.setFonction(personne.getFonction());
        return dto;
    }

    /**
     * Créer une personne à charge pour l'adhérent connecté
     */
    @Transactional
    public BeneficiaryDTO creerPersonneACharge(CreatePersonneAChargeDTO dto, MultipartFile photo, UUID adherentId) {
        // Récupérer l'adhérent
        Adherent adherent = adherentRepository.findById(adherentId)
                .orElseThrow(() -> new IllegalArgumentException("Adhérent non trouvé avec l'ID : " + adherentId));

        if (adherent.getDeletedAt() != null) {
            throw new IllegalArgumentException("Cet adhérent a été supprimé");
        }

        // Vérifier la localité
        Localite localite = localiteRepository.findById(dto.getLocaliteId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Localité non trouvée avec l'ID : " + dto.getLocaliteId()));

        // Créer la personne à charge
        PersonneACharge personne = new PersonneACharge();
        personne.setAdherent(adherent);
        personne.setMatricule(genererMatricule(adherent.getLocalite().getMutuelleId()));
        personne.setNom(dto.getNom());
        personne.setPrenom(dto.getPrenom());
        personne.setSexe(dto.getSexe());
        personne.setVillageLocalite(localite);
        personne.setSituationMatrimoniale(dto.getSituationMatrimoniale());
        personne.setLieuNaissance(dto.getLieuNaissance());
        personne.setDateNaissance(dto.getDateNaissance());
        personne.setAdresse(dto.getAdresse());
        personne.setTelephone(dto.getTelephone());
        personne.setEmail(dto.getEmail());
        personne.setFonction(dto.getFonction());
        personne.setLienParente(dto.getLienParente());
        personne.setStatut("ACTIF");
        personne.setDateAdhesion(LocalDate.now());
        // dateAdhesion sera définie par la base de données (createdAt)

        // Sauvegarder d'abord pour obtenir l'ID
        personne = personneAChargeRepository.save(personne);

        // Gérer l'upload de la photo (obligatoire)
        if (photo == null || photo.isEmpty()) {
            throw new IllegalArgumentException("La photo est obligatoire");
        }
        String photoUrl = sauvegarderPhoto(photo, personne.getId());
        personne.setPhotoUrl(photoUrl);
        personne = personneAChargeRepository.save(personne);

        return mapPersonneAChargeToDTO(personne);
    }

    /**
     * Supprimer une personne à charge (soft delete)
     */
    @Transactional
    public void supprimerPersonneACharge(UUID personneAChargeId, UUID adherentId) {
        // Récupérer la personne à charge
        PersonneACharge personne = personneAChargeRepository.findById(personneAChargeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Personne à charge non trouvée avec l'ID : " + personneAChargeId));

        // Vérifier que la personne appartient à cet adhérent
        if (!personne.getAdherent().getId().equals(adherentId)) {
            throw new IllegalArgumentException(
                    "Cette personne à charge n'appartient pas à l'adhérent connecté");
        }

        if (personne.getDeletedAt() != null) {
            throw new IllegalArgumentException("Cette personne a déjà été supprimée");
        }

        // Soft delete
        personne.setDeletedAt(LocalDateTime.now());
        personneAChargeRepository.save(personne);
    }

    /**
     * Récupérer les localités de la mutuelle de l'adhérent
     */
    @Transactional(readOnly = true)
    public List<LocaliteDTO> getLocalitesForAdherent(UUID adherentId) {
        // Récupérer l'adhérent
        Adherent adherent = adherentRepository.findById(adherentId)
                .orElseThrow(() -> new IllegalArgumentException("Adhérent non trouvé avec l'ID : " + adherentId));

        if (adherent.getDeletedAt() != null) {
            throw new IllegalArgumentException("Cet adhérent a été supprimé");
        }

        // Récupérer la mutuelle de l'adhérent
        UUID mutuelleId = adherent.getLocalite().getMutuelleId();

        // Récupérer les localités de la mutuelle
        List<Localite> localites = localiteRepository.findByMutuelleId(mutuelleId);

        // Mapper à des LocaliteDTO (id + nom uniquement)
        return localites.stream()
                .map(localite -> new LocaliteDTO(localite.getId(), localite.getNom()))
                .collect(Collectors.toList());
    }

    /**
     * Récupérer les packs de la mutuelle de l'adhérent
     */
    @Transactional(readOnly = true)
    public List<PackDTO> getPacksForAdherent(UUID adherentId) {
        // Récupérer l'adhérent
        Adherent adherent = adherentRepository.findById(adherentId)
                .orElseThrow(() -> new IllegalArgumentException("Adhérent non trouvé avec l'ID : " + adherentId));

        if (adherent.getDeletedAt() != null) {
            throw new IllegalArgumentException("Cet adhérent a été supprimé");
        }

        // Récupérer la mutuelle de l'adhérent
        UUID mutuelleId = adherent.getLocalite().getMutuelleId();

        // Récupérer les packs de la mutuelle
        var packs = packRepository.findPackListByMutuelleId(mutuelleId);

        // Mapper à des PackDTO (id + libelle + description + prix)
        return packs.stream()
                .map(pack -> new PackDTO(pack.getId(), pack.getLibelle(), pack.getDescription(), pack.getPrix()))
                .collect(Collectors.toList());
    }

    /**
     * Vérifier si un adhérent est à jour de sa cotisation (dateDebutSoins + 12
     * mois)
     */
    private boolean isAdherentAJourCotisation(UUID adherentId) {
        return cotisationRepository.isAdherentAJourCotisation(adherentId);
    }

    /**
     * Vérifier si une personne à charge est à jour de sa cotisation (dateDebutSoins
     * + 12 mois)
     */
    private boolean isPersonneAChargeAJourCotisation(UUID personneAChargeId) {
        return cotisationRepository.isPersonneAChargeAJourCotisation(personneAChargeId);
    }

    /**
     * Générer un matricule auto-incrémenté pour une personne à charge
     * Partage le même compteur que les adhérents
     */
    private String genererMatricule(UUID mutuelleId) {
        // Obtenir l'année courante
        int annee = java.time.Year.now().getValue();
        String yearPrefix = annee + "BFA%";

        // Chercher le dernier matricule de l'année en cours (parmi Adherent et
        // PersonneACharge)
        String dernierMatricule = personneAChargeRepository.findLastMatriculeByYearShared(yearPrefix).orElse(null);

        int nouveauNumero = 1;
        if (dernierMatricule != null && dernierMatricule.startsWith(annee + "BFA")) {
            // Extraire le numéro (2026BFA000001 -> 1)
            String numeroStr = dernierMatricule.substring(7); // Enlève "YYYYBFA"
            nouveauNumero = Integer.parseInt(numeroStr) + 1;
        }

        // Formater: YYYYBFA + numéro sur 6 chiffres
        return String.format("%dBFA%06d", annee, nouveauNumero);
    }

    /**
     * Sauvegarder la photo d'une personne à charge
     */
    private String sauvegarderPhoto(MultipartFile photo, UUID personneId) {
        try {
            // Créer le répertoire s'il n'existe pas
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Obtenir l'extension du fichier
            String originalFilename = photo.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : "";

            // Générer le nom du fichier: id.extension
            String filename = personneId + extension;
            Path filePath = uploadPath.resolve(filename);

            // Copier le fichier
            Files.copy(photo.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            return uploadDir + "/" + filename;
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la sauvegarde de la photo: " + e.getMessage(), e);
        }
    }

    /**
     * Récupérer l'historique de cotisation de l'adhérent et ses personnes à charge
     * Trié par date de paiement (plus récente d'abord)
     */
    @Transactional(readOnly = true)
    public List<CotisationHistoriqueDTO> getCotisationsHistoryForAdherent(UUID adherentId) {
        // Vérifier que l'adhérent existe
        Adherent adherent = adherentRepository.findById(adherentId)
                .orElseThrow(() -> new IllegalArgumentException("Adhérent non trouvé"));

        if (adherent.getDeletedAt() != null) {
            throw new IllegalArgumentException("Cet adhérent a été supprimé");
        }

        List<CotisationHistoriqueDTO> historique = new ArrayList<>();

        // Récupérer les cotisations de l'adhérent
        var cotisationsAdherent = cotisationRepository.findByAdherentId(adherentId);
        for (Cotisation cotisation : cotisationsAdherent) {
            if (cotisation.getDeletedAt() == null) {
                String packNom = getPackNom(cotisation.getEstStandard(), cotisation.getPackId());
                historique.add(new CotisationHistoriqueDTO(
                        cotisation.getId(),
                        "ADHERENT",
                        adherent.getNom(),
                        adherent.getPrenom(),
                        cotisation.getAnnee(),
                        cotisation.getMontantCotisation(),
                        cotisation.getMontantPaye(),
                        cotisation.getStatut(),
                        cotisation.getDatePaiement(),
                        cotisation.getDateDebutSoins(),
                        cotisation.getMethodePaiement(),
                        cotisation.getCreatedAt(),
                        cotisation.getEstStandard(),
                        packNom));
            }
        }

        // Récupérer les cotisations des personnes à charge
        var personnesACharge = personneAChargeRepository.findActivesByAdherentId(adherentId);
        for (PersonneACharge personne : personnesACharge) {
            var cotisationsPersonne = cotisationRepository.findByPersonneAChargeId(personne.getId());
            for (Cotisation cotisation : cotisationsPersonne) {
                if (cotisation.getDeletedAt() == null) {
                    String packNom = getPackNom(cotisation.getEstStandard(), cotisation.getPackId());
                    historique.add(new CotisationHistoriqueDTO(
                            cotisation.getId(),
                            "PERSONNE_A_CHARGE",
                            personne.getNom(),
                            personne.getPrenom(),
                            cotisation.getAnnee(),
                            cotisation.getMontantCotisation(),
                            cotisation.getMontantPaye(),
                            cotisation.getStatut(),
                            cotisation.getDatePaiement(),
                            cotisation.getDateDebutSoins(),
                            cotisation.getMethodePaiement(),
                            cotisation.getCreatedAt(),
                            cotisation.getEstStandard(),
                            packNom));
                }
            }
        }

        // Trier par date de paiement décroissante (plus récente d'abord)
        historique.sort((a, b) -> {
            if (a.getDatePaiement() == null)
                return 1;
            if (b.getDatePaiement() == null)
                return -1;
            return b.getDatePaiement().compareTo(a.getDatePaiement());
        });

        return historique;
    }

    /**
     * Récupérer le nom du pack basé sur estStandard et packId
     */
    private String getPackNom(Boolean estStandard, UUID packId) {
        if (estStandard != null && estStandard) {
            return "Standard";
        }

        // Si ce n'est pas standard, récupérer le nom du pack
        if (packId != null) {
            try {
                var pack = packRepository.findById(packId);
                if (pack.isPresent()) {
                    return pack.get().getLibelle();
                }
            } catch (Exception e) {
                // Si erreur, retourner null
            }
        }

        return null;
    }
}