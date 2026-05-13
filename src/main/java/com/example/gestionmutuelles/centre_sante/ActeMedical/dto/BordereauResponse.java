package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.Bordereau;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutBordereau;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Réponse pour un bordereau (liste ou détail)
 */
public record BordereauResponse(
                UUID id,
                String reference,
                CentreSanteInfo centreSante,
                MutuelleInfo mutuelle,
                LocalDate dateDebut,
                LocalDate dateFin,
                StatutBordereau statut,
                Integer nombreActes,
                BigDecimal montantTotal,
                BigDecimal montantPaye,
                BigDecimal montantRestant,
                List<LigneBordereauResponse> lignes,
                LocalDateTime dateEnvoi,
                LocalDateTime dateValidation,
                LocalDateTime dateRejet,
                String motifRejet,
                LocalDateTime dateRemboursement,
                Integer delaiMoyenPaiement,
                LocalDateTime createdAt,
                LocalDateTime updatedAt) {
        public record CentreSanteInfo(UUID id, String nom, String code) {
        }

        public record MutuelleInfo(UUID id, String nom, String code) {
        }

        public static BordereauResponse fromEntity(Bordereau bordereau) {
                return fromEntity(bordereau, null);
        }

        public static BordereauResponse fromEntity(Bordereau bordereau, Integer delaiMoyenPaiement) {
                return new BordereauResponse(
                                bordereau.getId(),
                                bordereau.getReference(),
                                new CentreSanteInfo(
                                                bordereau.getCentreSante().getId(),
                                                bordereau.getCentreSante().getNom(),
                                                bordereau.getCentreSante().getCode()),
                                new MutuelleInfo(
                                                bordereau.getMutuelle().getId(),
                                                bordereau.getMutuelle().getNom(),
                                                bordereau.getMutuelle().getCode()),
                                bordereau.getDateDebut(),
                                bordereau.getDateFin(),
                                bordereau.getStatut(),
                                bordereau.getNombreActes(),
                                bordereau.getMontantTotal(),
                                bordereau.getMontantPaye(),
                                bordereau.getMontantRestant(),
                                bordereau.getLignes().stream()
                                                .map(LigneBordereauResponse::fromEntity)
                                                .collect(Collectors.toList()),
                                bordereau.getDateEnvoi(),
                                bordereau.getDateValidation(),
                                bordereau.getDateRejet(),
                                bordereau.getMotifRejet(),
                                bordereau.getDateRemboursement(),
                                delaiMoyenPaiement,
                                bordereau.getCreatedAt(),
                                bordereau.getUpdatedAt());
        }

        /**
         * Version simplifiée sans les lignes pour la liste
         */
        public static BordereauResponse fromEntitySansLignes(Bordereau bordereau) {
                return fromEntitySansLignes(bordereau, null);
        }

        /**
         * Version simplifiée sans les lignes pour la liste avec délai
         */
        public static BordereauResponse fromEntitySansLignes(Bordereau bordereau, Integer delaiMoyenPaiement) {
                return new BordereauResponse(
                                bordereau.getId(),
                                bordereau.getReference(),
                                new CentreSanteInfo(
                                                bordereau.getCentreSante().getId(),
                                                bordereau.getCentreSante().getNom(),
                                                bordereau.getCentreSante().getCode()),
                                new MutuelleInfo(
                                                bordereau.getMutuelle().getId(),
                                                bordereau.getMutuelle().getNom(),
                                                bordereau.getMutuelle().getCode()),
                                bordereau.getDateDebut(),
                                bordereau.getDateFin(),
                                bordereau.getStatut(),
                                bordereau.getNombreActes(),
                                bordereau.getMontantTotal(),
                                bordereau.getMontantPaye(),
                                bordereau.getMontantRestant(),
                                null, // Pas de lignes dans la liste
                                bordereau.getDateEnvoi(),
                                bordereau.getDateValidation(),
                                bordereau.getDateRejet(),
                                bordereau.getMotifRejet(),
                                bordereau.getDateRemboursement(),
                                delaiMoyenPaiement,
                                bordereau.getCreatedAt(),
                                bordereau.getUpdatedAt());
        }
}
