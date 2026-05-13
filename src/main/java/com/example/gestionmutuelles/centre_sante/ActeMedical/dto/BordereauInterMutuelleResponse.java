package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import com.example.gestionmutuelles.Entity.BordereauInterMutualite;
import com.example.gestionmutuelles.Enum.StatutBordereauInterMutualite;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO de réponse pour les bordereaux inter-mutuelles
 */
public record BordereauInterMutuelleResponse(
        UUID id,
        UUID mutuelleCreanciereId,
        String mutuelleCreancierNom,
        UUID mutuelleDebictriceId,
        String mutuelleDébictriceNom,
        LocalDate dateCreation,
        LocalDate dateDebut,
        LocalDate dateFin,
        StatutBordereauInterMutualite statut,
        Integer nombreActes,
        BigDecimal montantTotal,
        BigDecimal montantPaye,
        String reference,
        String observations) {

    public static BordereauInterMutuelleResponse fromEntity(BordereauInterMutualite bordereau) {
        return new BordereauInterMutuelleResponse(
                bordereau.getId(),
                bordereau.getMutuelleCreanciere().getId(),
                bordereau.getMutuelleCreanciere().getNom(),
                bordereau.getMutuelleDébitrice().getId(),
                bordereau.getMutuelleDébitrice().getNom(),
                bordereau.getDateCreation(),
                bordereau.getDateDebut(),
                bordereau.getDateFin(),
                bordereau.getStatut(),
                bordereau.getNombreActes(),
                bordereau.getMontantTotal(),
                bordereau.getMontantPaye() != null ? bordereau.getMontantPaye() : BigDecimal.ZERO,
                bordereau.getReference(),
                bordereau.getObservations());
    }
}
