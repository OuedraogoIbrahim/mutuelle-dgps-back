package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutActeMedical;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.ActeMedicalPayeeParBeneficiaire;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * DTO de réponse pour un acte médical
 */
public record ActeMedicalResponse(
                UUID id,
                LocalDate dateActe,
                BeneficiaireInfo beneficiaire,
                CentreSanteInfo centreSante,
                ConventionInfo convention,
                MutuelleInfo mutuelle,
                BigDecimal montantTotal,
                BigDecimal partBeneficiaire,
                BigDecimal partMutuelle,
                StatutActeMedical statut,
                List<LigneResponse> lignes,
                Boolean estRembourceMutuelle,
                LocalDateTime createdAt,
                LocalDateTime updatedAt) {
        public static record BeneficiaireInfo(
                        UUID id,
                        String nom,
                        String prenom,
                        String numeroCarteAdherent) {
        }

        public static record CentreSanteInfo(
                        UUID id,
                        String nom,
                        String code) {
        }

        public static record ConventionInfo(
                        UUID id,
                        String reference,
                        LocalDate dateDebut,
                        BigDecimal tauxCouverture) {
        }

        public static record MutuelleInfo(
                        UUID id,
                        String nom,
                        String code) {
        }

        public static record LigneResponse(
                        UUID id,
                        String typeSoins,
                        String serviceSoins,
                        BigDecimal montant) {
        }

        public static ActeMedicalResponse fromEntity(
                        com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.ActeMedical acteMedical) {
                // Récupérer les informations du bénéficiaire (adhérent ou personne à charge)
                UUID beneficiaireId;
                String nom;
                String prenom;
                String numeroCarteAdherent;

                if (acteMedical.getAdherent() != null) {
                        beneficiaireId = acteMedical.getAdherent().getId();
                        nom = acteMedical.getAdherent().getNom();
                        prenom = acteMedical.getAdherent().getPrenom();
                        numeroCarteAdherent = acteMedical.getAdherent().getMatricule();
                } else if (acteMedical.getPersonneACharge() != null) {
                        beneficiaireId = acteMedical.getPersonneACharge().getId();
                        nom = acteMedical.getPersonneACharge().getNom();
                        prenom = acteMedical.getPersonneACharge().getPrenom();
                        // Générer un numéro de carte pour la personne à charge
                        numeroCarteAdherent = acteMedical.getPersonneACharge().getAdherent() != null
                                        ? acteMedical.getPersonneACharge().getAdherent().getMatricule() + "-" +
                                                        acteMedical.getPersonneACharge().getId().toString().substring(0,
                                                                        8)
                                        : acteMedical.getPersonneACharge().getId().toString();
                } else {
                        throw new IllegalStateException(
                                        "L'acte médical doit avoir un bénéficiaire (adhérent ou personne à charge)");
                }

                return new ActeMedicalResponse(
                                acteMedical.getId(),
                                acteMedical.getDateActe(),
                                new BeneficiaireInfo(
                                                beneficiaireId,
                                                nom,
                                                prenom,
                                                numeroCarteAdherent),
                                new CentreSanteInfo(
                                                acteMedical.getCentreSante().getId(),
                                                acteMedical.getCentreSante().getNom(),
                                                acteMedical.getCentreSante().getCode()),
                                new ConventionInfo(
                                                acteMedical.getConvention().getId(),
                                                acteMedical.getConvention().getReference(),
                                                acteMedical.getConvention().getDateDebut(),
                                                acteMedical.getConvention().getTauxCouverture()),
                                new MutuelleInfo(
                                                acteMedical.getMutuelle().getId(),
                                                acteMedical.getMutuelle().getNom(),
                                                acteMedical.getMutuelle().getCode()),
                                acteMedical.getMontantTotal(),
                                acteMedical.getPartBeneficiaire(),
                                acteMedical.getPartMutuelle(),
                                acteMedical.getStatut(),
                                acteMedical.getLignes().stream()
                                                .map(ligne -> new LigneResponse(
                                                                ligne.getId(),
                                                                ligne.getTypeSoins(),
                                                                ligne.getServiceSoins(),
                                                                ligne.getMontant()))
                                                .collect(Collectors.toList()),
                                false, // estRembourceMutuelle = false par défaut pour les actes normaux
                                acteMedical.getCreatedAt(),
                                acteMedical.getUpdatedAt());
        }

        /**
         * Convertit un acte médical payé par le bénéficiaire en réponse
         */
        public static ActeMedicalResponse fromEntity(ActeMedicalPayeeParBeneficiaire acteMedical) {
                // Récupérer les informations du bénéficiaire (adhérent ou personne à charge)
                UUID beneficiaireId;
                String nom;
                String prenom;
                String numeroCarteAdherent;

                if (acteMedical.getAdherent() != null) {
                        beneficiaireId = acteMedical.getAdherent().getId();
                        nom = acteMedical.getAdherent().getNom();
                        prenom = acteMedical.getAdherent().getPrenom();
                        numeroCarteAdherent = acteMedical.getAdherent().getMatricule();
                } else if (acteMedical.getPersonneACharge() != null) {
                        beneficiaireId = acteMedical.getPersonneACharge().getId();
                        nom = acteMedical.getPersonneACharge().getNom();
                        prenom = acteMedical.getPersonneACharge().getPrenom();
                        // Générer un numéro de carte pour la personne à charge
                        numeroCarteAdherent = acteMedical.getPersonneACharge().getAdherent() != null
                                        ? acteMedical.getPersonneACharge().getAdherent().getMatricule() + "-" +
                                                        acteMedical.getPersonneACharge().getId().toString().substring(0,
                                                                        8)
                                        : acteMedical.getPersonneACharge().getId().toString();
                } else {
                        throw new IllegalStateException(
                                        "L'acte médical doit avoir un bénéficiaire (adhérent ou personne à charge)");
                }

                return new ActeMedicalResponse(
                                acteMedical.getId(),
                                acteMedical.getDateActe(),
                                new BeneficiaireInfo(
                                                beneficiaireId,
                                                nom,
                                                prenom,
                                                numeroCarteAdherent),
                                new CentreSanteInfo(
                                                acteMedical.getCentreSante().getId(),
                                                acteMedical.getCentreSante().getNom(),
                                                acteMedical.getCentreSante().getCode()),
                                new ConventionInfo(
                                                acteMedical.getConvention().getId(),
                                                acteMedical.getConvention().getReference(),
                                                acteMedical.getConvention().getDateDebut(),
                                                acteMedical.getConvention().getTauxCouverture()),
                                new MutuelleInfo(
                                                acteMedical.getMutuelle().getId(),
                                                acteMedical.getMutuelle().getNom(),
                                                acteMedical.getMutuelle().getCode()),
                                acteMedical.getMontantTotal(),
                                acteMedical.getPartBeneficiaire(),
                                acteMedical.getPartMutuelle(),
                                null, // Pas de statut pour les actes payés par le bénéficiaire
                                acteMedical.getLignes().stream()
                                                .map(ligne -> new LigneResponse(
                                                                ligne.getId(),
                                                                ligne.getTypeSoins(),
                                                                ligne.getServiceSoins(),
                                                                ligne.getMontant()))
                                                .collect(Collectors.toList()),
                                acteMedical.getEstRembourceMutuelle(), // Inclure le statut de remboursement
                                acteMedical.getCreatedAt(),
                                acteMedical.getUpdatedAt());
        }

        /**
         * Convertit un acte médical inter-mutuelle en réponse
         * Note : Les informations du bénéficiaire doivent être chargées séparément
         * car l'acte stocke juste l'ID du bénéficiaire
         */
        public static ActeMedicalResponse fromInterMutuelleEntity(
                        com.example.gestionmutuelles.Entity.ActeMedicalInterMutualite acteMedical) {
                // Note : Pour avoir les détails du bénéficiaire (nom, prénom, numéro carte),
                // il faut utiliser une méthode surchargée qui prend en paramètre les repos
                return fromInterMutuelleEntity(acteMedical, null, null);
        }

        /**
         * Convertit un acte médical inter-mutuelle en réponse avec chargement des infos
         * bénéficiaire
         */
        public static ActeMedicalResponse fromInterMutuelleEntity(
                        com.example.gestionmutuelles.Entity.ActeMedicalInterMutualite acteMedical,
                        com.example.gestionmutuelles.Mutuelle.Adherent.Repository.AdherentRepository adherentRepository,
                        com.example.gestionmutuelles.Mutuelle.PersonneACharge.Repository.PersonneAChargeRepository personneAChargeRepository) {
                // Convertir les lignes en réponse
                List<LigneResponse> lignesResponse = acteMedical.getLignes().stream()
                                .map(ligne -> new LigneResponse(
                                                ligne.getId(),
                                                ligne.getTypeSoins(),
                                                ligne.getServiceSoins(),
                                                ligne.getMontant()))
                                .collect(Collectors.toList());

                // Charger les infos du bénéficiaire
                String nomBeneficiaire = "";
                String prenomBeneficiaire = "";
                String numeroCarte = "";

                if (adherentRepository != null) {
                        var adherent = adherentRepository.findById(acteMedical.getBeneficiaireId());
                        if (adherent.isPresent()) {
                                nomBeneficiaire = adherent.get().getNom();
                                prenomBeneficiaire = adherent.get().getPrenom();
                                numeroCarte = adherent.get().getMatricule();
                        }
                } else if (personneAChargeRepository != null) {
                        var personne = personneAChargeRepository.findById(acteMedical.getBeneficiaireId());
                        if (personne.isPresent()) {
                                nomBeneficiaire = personne.get().getNom();
                                prenomBeneficiaire = personne.get().getPrenom();
                                if (personne.get().getAdherent() != null) {
                                        numeroCarte = personne.get().getAdherent().getMatricule() + "-" +
                                                        acteMedical.getBeneficiaireId().toString().substring(0, 8);
                                }
                        }
                }

                // Charger les infos de la convention
                String referenceConvention = "";
                LocalDate dateDebut = null;
                BigDecimal tauxCouverture = BigDecimal.ZERO;

                if (acteMedical.getConvention() != null) {
                        // InterMutualite n'a pas de getReference(), on utilise une chaîne vide
                        referenceConvention = "";
                        // Utiliser dateSignature de InterMutualite comme dateDebut
                        dateDebut = acteMedical.getConvention().getDateSignature();
                        // Calculer le tauxCouverture depuis les parts : (partMutuelle / montant) * 100
                        if (acteMedical.getMontant() != null && acteMedical.getMontant().compareTo(BigDecimal.ZERO) > 0
                                        && acteMedical.getPartMutuelle() != null) {
                                tauxCouverture = acteMedical.getPartMutuelle()
                                                .divide(acteMedical.getMontant(), 2, java.math.RoundingMode.HALF_UP)
                                                .multiply(new BigDecimal("100"));
                        }
                }

                return new ActeMedicalResponse(
                                acteMedical.getId(),
                                acteMedical.getDateActe(),
                                new BeneficiaireInfo(
                                                acteMedical.getBeneficiaireId(),
                                                nomBeneficiaire,
                                                prenomBeneficiaire,
                                                numeroCarte),
                                new CentreSanteInfo(
                                                acteMedical.getCentreSante().getId(),
                                                acteMedical.getCentreSante().getNom(),
                                                acteMedical.getCentreSante().getCode()),
                                new ConventionInfo(
                                                acteMedical.getConvention() != null
                                                                ? acteMedical.getConvention().getId()
                                                                : null,
                                                referenceConvention,
                                                dateDebut,
                                                tauxCouverture),
                                new MutuelleInfo(
                                                acteMedical.getMutuellePrestataire().getId(),
                                                acteMedical.getMutuellePrestataire().getNom(),
                                                acteMedical.getMutuellePrestataire().getCode()),
                                acteMedical.getMontant(),
                                acteMedical.getPartBeneficiaire() != null ? acteMedical.getPartBeneficiaire()
                                                : BigDecimal.ZERO,
                                acteMedical.getPartMutuelle() != null ? acteMedical.getPartMutuelle() : BigDecimal.ZERO,
                                acteMedical.getStatut(),
                                lignesResponse,
                                false, // estRembourceMutuelle = false pour les actes inter-mutuels
                                java.time.LocalDateTime.ofInstant(acteMedical.getCreatedAt(),
                                                java.time.ZoneId.systemDefault()),
                                java.time.LocalDateTime.ofInstant(acteMedical.getUpdatedAt(),
                                                java.time.ZoneId.systemDefault()));
        }
}
