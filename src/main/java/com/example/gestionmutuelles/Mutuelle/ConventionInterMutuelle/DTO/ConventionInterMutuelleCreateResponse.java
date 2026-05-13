package com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.DTO;

import java.util.List;
import java.util.UUID;

/**
 * DTO pour la réponse de création de conventions en batch
 * Inclut les succès et les échecs
 */
public class ConventionInterMutuelleCreateResponse {

    private List<ConventionSuccess> successes; // Conventions créées avec succès
    private List<ConventionFailure> failures; // Conventions qui n'ont pas pu être créées

    // DTO interne pour les succès
    public static class ConventionSuccess {
        private UUID conventionId;
        private UUID mutuellePartenaire;

        public ConventionSuccess(UUID conventionId, UUID mutuellePartenaire) {
            this.conventionId = conventionId;
            this.mutuellePartenaire = mutuellePartenaire;
        }

        public UUID getConventionId() {
            return conventionId;
        }

        public void setConventionId(UUID conventionId) {
            this.conventionId = conventionId;
        }

        public UUID getMutuellePartenaire() {
            return mutuellePartenaire;
        }

        public void setMutuellePartenaire(UUID mutuellePartenaire) {
            this.mutuellePartenaire = mutuellePartenaire;
        }
    }

    // DTO interne pour les échecs
    public static class ConventionFailure {
        private UUID mutuelleId;
        private String reason; // Raison de l'échec (ex: convention active existe déjà)

        public ConventionFailure(UUID mutuelleId, String reason) {
            this.mutuelleId = mutuelleId;
            this.reason = reason;
        }

        public UUID getMutuelleId() {
            return mutuelleId;
        }

        public void setMutuelleId(UUID mutuelleId) {
            this.mutuelleId = mutuelleId;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }

    // Constructeurs
    public ConventionInterMutuelleCreateResponse() {
    }

    public ConventionInterMutuelleCreateResponse(List<ConventionSuccess> successes,
            List<ConventionFailure> failures) {
        this.successes = successes;
        this.failures = failures;
    }

    // Getters & Setters
    public List<ConventionSuccess> getSuccesses() {
        return successes;
    }

    public void setSuccesses(List<ConventionSuccess> successes) {
        this.successes = successes;
    }

    public List<ConventionFailure> getFailures() {
        return failures;
    }

    public void setFailures(List<ConventionFailure> failures) {
        this.failures = failures;
    }
}
