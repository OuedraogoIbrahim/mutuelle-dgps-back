package com.example.gestionmutuelles.Enum;

/**
 * Types de documents requis pour une demande d'agrément
 */
public enum TypeDocumentAgrement {
    /**
     * Demande d'agrément dûment renseignée et timbrée (500 FCFA)
     */
    DEMANDE_AGREMENT("Demande d'agrément dûment renseignée et timbrée (500 FCFA)"),

    /**
     * Procès-verbal de l'Assemblée Générale constitutive signé
     */
    PROCES_VERBAL_AG("Procès-verbal de l'Assemblée Générale constitutive signé"),

    /**
     * Extraits de casier judiciaire de moins de trois (03) mois des membres du
     * Conseil d'administration et de l'organe de contrôle
     */
    CASIER_JUDICIAIRE(
            "Extraits de casier judiciaire de moins de trois (03) mois des membres du Conseil d'administration et de l'organe de contrôle"),

    /**
     * Rapport d'étude de faisabilité
     */
    RAPPORT_FAISABILITE("Rapport d'étude de faisabilité"),

    /**
     * Statuts de la mutuelle (trois copies certifiées conformes)
     */
    STATUTS_MUTUELLE("Statuts de la mutuelle (trois copies certifiées conformes)"),

    /**
     * Règlement intérieur (trois copies certifiées conformes)
     */
    REGLEMENT_INTERIEUR("Règlement intérieur (trois copies certifiées conformes)");

    private final String description;

    TypeDocumentAgrement(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
