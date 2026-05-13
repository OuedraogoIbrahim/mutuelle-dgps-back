package com.example.gestionmutuelles.Enum;

/**
 * Enum représentant le type de convention Union
 */
public enum ConventionType {
    FEDERATION("Fédération"),
    CENTRE_SANTE("Centre de Santé");

    private final String description;

    ConventionType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
