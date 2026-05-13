package com.example.gestionmutuelles.Gestion_des_Mutuelles.beneficiaire.service;

import com.example.gestionmutuelles.Entity.Adherent;
import com.example.gestionmutuelles.Entity.Cotisation;
import com.example.gestionmutuelles.Entity.PersonneACharge;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.beneficiaire.dto.BeneficiaireDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.Repository.CotisationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Mutuelle.Adherent.Repository.AdherentRepository;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.Repository.PersonneAChargeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class BeneficiaireService {

        private final AdherentRepository adherentRepository;
        private final PersonneAChargeRepository personneAChargeRepository;
        private final MutuelleRepository mutuelleRepository;
        private final CotisationRepository cotisationRepository;

        public BeneficiaireService(
                        AdherentRepository adherentRepository,
                        PersonneAChargeRepository personneAChargeRepository,
                        MutuelleRepository mutuelleRepository,
                        CotisationRepository cotisationRepository) {
                this.adherentRepository = adherentRepository;
                this.personneAChargeRepository = personneAChargeRepository;
                this.mutuelleRepository = mutuelleRepository;
                this.cotisationRepository = cotisationRepository;
        }

        /**
         * Récupère tous les bénéficiaires (adhérents + personnes à charge)
         * Récupère seulement ceux qui ne sont pas supprimés (deletedAt IS NULL)
         * Applique les filtres : mutuelleId, dateAdhesion, nom, prenom
         */
        public Page<BeneficiaireDTO> getAllBeneficiaires(
                        UUID mutuelleId,
                        LocalDate dateAdhesionDebut,
                        LocalDate dateAdhesionFin,
                        String nom,
                        String prenom,
                        Pageable pageable) {

                List<BeneficiaireDTO> allBeneficiaires = new ArrayList<>();

                // Récupérer tous les adhérents non supprimés
                List<Adherent> adherents = adherentRepository
                                .findAll((root, query, cb) -> cb.isNull(root.get("deletedAt")));

                // Filtrer les adhérents selon les critères
                adherents.stream()
                                .filter(a -> mutuelleId == null
                                                || (a.getLocalite() != null
                                                                && a.getLocalite().getMutuelleId().equals(mutuelleId)))
                                .filter(a -> dateAdhesionDebut == null
                                                || (a.getDateAdhesion() != null
                                                                && !a.getDateAdhesion().isBefore(dateAdhesionDebut)))
                                .filter(a -> dateAdhesionFin == null
                                                || (a.getDateAdhesion() != null
                                                                && !a.getDateAdhesion().isAfter(dateAdhesionFin)))
                                .filter(a -> nom == null
                                                || (a.getNom() != null && a.getNom().toLowerCase()
                                                                .contains(nom.toLowerCase())))
                                .filter(a -> prenom == null
                                                || (a.getPrenom() != null && a.getPrenom().toLowerCase()
                                                                .contains(prenom.toLowerCase())))
                                .forEach(adherent -> allBeneficiaires.add(toDTO(adherent)));

                // Récupérer toutes les personnes à charge non supprimées
                List<PersonneACharge> personnes = personneAChargeRepository
                                .findAll((root, query, cb) -> cb.isNull(root.get("deletedAt")));

                // Filtrer les personnes à charge selon les critères
                personnes.stream()
                                .filter(p -> mutuelleId == null
                                                || (p.getAdherent() != null && p.getAdherent().getLocalite() != null
                                                                && p.getAdherent().getLocalite().getMutuelleId()
                                                                                .equals(mutuelleId)))
                                .filter(p -> dateAdhesionDebut == null
                                                || (p.getDateAdhesion() != null
                                                                && !p.getDateAdhesion().isBefore(dateAdhesionDebut)))
                                .filter(p -> dateAdhesionFin == null
                                                || (p.getDateAdhesion() != null
                                                                && !p.getDateAdhesion().isAfter(dateAdhesionFin)))
                                .filter(p -> nom == null
                                                || (p.getNom() != null && p.getNom().toLowerCase()
                                                                .contains(nom.toLowerCase())))
                                .filter(p -> prenom == null
                                                || (p.getPrenom() != null && p.getPrenom().toLowerCase()
                                                                .contains(prenom.toLowerCase())))
                                .forEach(personne -> allBeneficiaires.add(toDTO(personne)));

                // Trier par date de création décroissante
                allBeneficiaires.sort((b1, b2) -> {
                        if (b1.getCreatedAt() == null || b2.getCreatedAt() == null) {
                                return 0;
                        }
                        return b2.getCreatedAt().compareTo(b1.getCreatedAt());
                });

                // Pagination manuelle
                int start = (int) pageable.getOffset();
                int end = Math.min((start + pageable.getPageSize()), allBeneficiaires.size());
                List<BeneficiaireDTO> pageContent = allBeneficiaires.subList(start, end);

                return new PageImpl<>(pageContent, pageable, allBeneficiaires.size());
        }

        /**
         * Récupère un bénéficiaire par ID (adhérent ou personne à charge)
         */
        public BeneficiaireDTO getBeneficiaireById(UUID id, String type) {
                if ("ADHERENT".equals(type)) {
                        Adherent adherent = adherentRepository.findById(id)
                                        .orElseThrow(() -> new RuntimeException("Adhérent non trouvé"));
                        return toDTO(adherent);
                } else if ("PERSONNE_A_CHARGE".equals(type)) {
                        PersonneACharge personne = personneAChargeRepository.findById(id)
                                        .orElseThrow(() -> new RuntimeException("Personne à charge non trouvée"));
                        return toDTO(personne);
                } else {
                        throw new IllegalArgumentException("Type de bénéficiaire invalide: " + type);
                }
        }

        /**
         * Conversion Adherent → BeneficiaireDTO
         */
        private BeneficiaireDTO toDTO(Adherent adherent) {
                BeneficiaireDTO dto = new BeneficiaireDTO();
                dto.setId(adherent.getId());
                dto.setType("ADHERENT");
                dto.setMatricule(adherent.getMatricule());
                dto.setNom(adherent.getNom());
                dto.setPrenom(adherent.getPrenom());
                dto.setDateNaissance(adherent.getDateNaissance());
                dto.setSexe(adherent.getSexe());
                dto.setTelephone(adherent.getTelephone());
                dto.setEmail(adherent.getEmail());
                dto.setAdresse(adherent.getAdresse());
                dto.setDateAdhesion(adherent.getDateAdhesion());
                dto.setStatut(adherent.getStatut());
                dto.setCreatedAt(adherent.getCreatedAt());

                // Calcul du statut cotisante : vérifier la cotisation de l'année courante
                Integer annee = java.time.Year.now().getValue();
                java.util.Optional<Cotisation> cotisation = cotisationRepository
                                .findByAdherentAndAnnee(adherent.getId(), annee);

                if (cotisation.isPresent()) {
                        Cotisation cot = cotisation.get();
                        if (cot.getDateDebutSoins() != null) {
                                LocalDate dateExpiration = cot.getDateDebutSoins().toLocalDate().plusMonths(12);
                                if (LocalDate.now().isBefore(dateExpiration)
                                                || LocalDate.now().isEqual(dateExpiration)) {
                                        dto.setStatutCotisante("à jour");
                                } else {
                                        dto.setStatutCotisante("non à jour");
                                }
                        } else {
                                dto.setStatutCotisante("non à jour");
                        }
                } else {
                        dto.setStatutCotisante("non à jour");
                }

                if (adherent.getLocalite() != null) {
                        dto.setLocaliteNom(adherent.getLocalite().getNom());
                        dto.setMutuelleId(adherent.getLocalite().getMutuelleId());

                        // Récupérer le nom de la mutuelle
                        mutuelleRepository.findById(adherent.getLocalite().getMutuelleId())
                                        .ifPresent(mutuelle -> dto.setMutuelleNom(mutuelle.getNom()));
                }

                return dto;
        }

        /**
         * Conversion PersonneACharge → BeneficiaireDTO
         */
        private BeneficiaireDTO toDTO(PersonneACharge personne) {
                BeneficiaireDTO dto = new BeneficiaireDTO();
                dto.setId(personne.getId());
                dto.setType("PERSONNE_A_CHARGE");
                dto.setMatricule(personne.getMatricule());
                dto.setNom(personne.getNom());
                dto.setPrenom(personne.getPrenom());
                dto.setDateNaissance(personne.getDateNaissance());
                dto.setSexe(personne.getSexe());
                dto.setTelephone(personne.getTelephone());
                dto.setEmail(personne.getEmail());
                dto.setAdresse(personne.getAdresse());
                dto.setDateAdhesion(personne.getDateAdhesion());
                dto.setStatut(personne.getStatut());
                dto.setLienParente(personne.getLienParente());
                dto.setCreatedAt(personne.getCreatedAt() != null
                                ? LocalDateTime.ofInstant(personne.getCreatedAt(), java.time.ZoneId.systemDefault())
                                : null);

                // Calcul du statut cotisante : vérifier la cotisation de l'année courante
                Integer annee = java.time.Year.now().getValue();
                java.util.Optional<Cotisation> cotisation = cotisationRepository
                                .findByPersonneAChargeAndAnnee(personne.getId(), annee);

                if (cotisation.isPresent()) {
                        Cotisation cot = cotisation.get();
                        if (cot.getDateDebutSoins() != null) {
                                LocalDate dateExpiration = cot.getDateDebutSoins().toLocalDate().plusMonths(12);
                                if (LocalDate.now().isBefore(dateExpiration)
                                                || LocalDate.now().isEqual(dateExpiration)) {
                                        dto.setStatutCotisante("à jour");
                                } else {
                                        dto.setStatutCotisante("non à jour");
                                }
                        } else {
                                dto.setStatutCotisante("non à jour");
                        }
                } else {
                        dto.setStatutCotisante("non à jour");
                }

                if (personne.getAdherent() != null) {
                        dto.setAdherentId(personne.getAdherent().getId());
                        dto.setAdherentNom(personne.getAdherent().getNom());
                        dto.setAdherentPrenom(personne.getAdherent().getPrenom());

                        if (personne.getAdherent().getLocalite() != null) {
                                dto.setMutuelleId(personne.getAdherent().getLocalite().getMutuelleId());

                                // Récupérer le nom de la mutuelle
                                mutuelleRepository.findById(personne.getAdherent().getLocalite().getMutuelleId())
                                                .ifPresent(mutuelle -> dto.setMutuelleNom(mutuelle.getNom()));
                        }
                }

                if (personne.getVillageLocalite() != null) {
                        dto.setLocaliteNom(personne.getVillageLocalite().getNom());
                }

                return dto;
        }
}
