package com.example.gestionmutuelles.Enum;

/**
 * Énumération représentant les statuts possibles d'un acte médical
 * inter-mutuelle
 */
public enum StatutActeInterMutualite {
    ENREGISTRE("Acte enregistré"),
    ACCEPTE("Acte accepté"),
    REMBOURSEMENT_DEMANDE("Remboursement demandé");

    private final String description;

    StatutActeInterMutualite(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
