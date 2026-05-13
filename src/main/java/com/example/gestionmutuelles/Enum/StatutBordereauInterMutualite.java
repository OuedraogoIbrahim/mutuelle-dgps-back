package com.example.gestionmutuelles.Enum;

/**
 * Énumération représentant les statuts possibles d'un bordereau inter-mutuelle
 * Alignés avec les statuts des bordereaux classiques pour cohérence
 */
public enum StatutBordereauInterMutualite {
    BROUILLON("Brouillon - en cours de préparation"),
    SOUMIS("Soumis - en attente d'acceptation par la mutuelle bénéficiaire"),
    ENVOYE("Envoyé - bordereau transmis à la mutuelle bénéficiaire"),
    VALIDE("Validé - accepté par la mutuelle bénéficiaire"),
    REJETE("Rejeté - rejeté par la mutuelle bénéficiaire"),
    PARTIELLEMENT_PAYE("Partiellement payé - remboursement partiel effectué"),
    REMBOURSE("Remboursé - remboursement complet effectué");

    private final String description;

    StatutBordereauInterMutualite(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
