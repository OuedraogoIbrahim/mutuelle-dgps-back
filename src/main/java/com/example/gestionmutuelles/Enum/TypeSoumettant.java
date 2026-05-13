package com.example.gestionmutuelles.Enum;

/**
 * Enum représentant le type d'entité qui a soumis une actualité
 * Utilisé pour le polymorphisme de las source des actualités
 */
public enum TypeSoumettant {
    ADMIN("Administrateur"),
    MUTUELLE("Mutuelle"),
    FEDERATION("Fédération"),
    UNION("Union"),
    STRUCTURE_APPUI("Structure d'appui");

    private final String label;

    TypeSoumettant(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
