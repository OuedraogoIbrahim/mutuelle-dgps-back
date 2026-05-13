package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import java.util.List;
import java.util.UUID;

/**
 * DTO de réponse pour la vérification d'éligibilité
 */
public record EligibiliteResponse(
                boolean eligible,
                String message,
                BeneficiaireInfo beneficiaire,
                MutuelleInfo mutuelle,
                ConventionInfo convention,
                List<ServiceInfo> services,
                List<TypeServiceInfo> typesServices,
                MutuelleViaInterMutuelleInfo mutuelleViaInterMutuelle) {
        public static record BeneficiaireInfo(
                        UUID id,
                        String nom,
                        String prenom,
                        String numeroCarteAdherent,
                        String typeBeneficiaire, // ADHERENT ou PERSONNE_A_CHARGE
                        boolean actif,
                        boolean aJourCotisation) {
        }

        public static record MutuelleInfo(
                        UUID id,
                        String nom,
                        String code) {
        }

        public static record ConventionInfo(
                        UUID id,
                        String reference,
                        java.time.LocalDate dateDebut,
                        java.math.BigDecimal tauxCouverture) {
        }

        public static record ServiceInfo(
                        UUID id,
                        String code,
                        String libelle,
                        String description,
                        UUID typeServiceId) {
        }

        public static record TypeServiceInfo(
                        UUID id,
                        String code,
                        String libelle) {
        }

        public static record MutuelleViaInterMutuelleInfo(
                        UUID id,
                        String nom) {
        }

        public static EligibiliteResponse nonEligible(String message) {
                return new EligibiliteResponse(false, message, null, null, null, null, null, null);
        }

        public static EligibiliteResponse eligible(
                        BeneficiaireInfo beneficiaire,
                        MutuelleInfo mutuelle,
                        ConventionInfo convention,
                        List<ServiceInfo> services,
                        List<TypeServiceInfo> typesServices) {
                return new EligibiliteResponse(
                                true,
                                "Bénéficiaire éligible aux soins",
                                beneficiaire,
                                mutuelle,
                                convention,
                                services,
                                typesServices,
                                null);
        }

        public static EligibiliteResponse eligibleViaInterMutuelle(
                        BeneficiaireInfo beneficiaire,
                        MutuelleInfo mutuelle,
                        ConventionInfo convention,
                        List<ServiceInfo> services,
                        List<TypeServiceInfo> typesServices,
                        MutuelleViaInterMutuelleInfo mutuelleViaInterMutuelle) {
                return new EligibiliteResponse(
                                true,
                                "Bénéficiaire éligible aux soins via convention inter-mutuelle",
                                beneficiaire,
                                mutuelle,
                                convention,
                                services,
                                typesServices,
                                mutuelleViaInterMutuelle);
        }
}
