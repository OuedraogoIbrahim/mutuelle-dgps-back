package com.example.gestionmutuelles.Enum;

/**
 * Énumération représentant les statuts possibles d'une convention
 * inter-mutuelle
 */
public enum StatutConvention {
    ACTIVE("Convention active"),
    INACTIVE("Convention inactive");

    private final String description;

    StatutConvention(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
