package com.example.gestionmutuelles.Enum;

/**
 * Enum représentant le sens d'une opération comptable
 */
public enum SensOperation {
    RECETTE("Recette"),
    DEPENSE("Dépense");

    private final String label;

    SensOperation(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
