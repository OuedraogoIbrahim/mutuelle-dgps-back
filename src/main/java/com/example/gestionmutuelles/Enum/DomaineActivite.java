package com.example.gestionmutuelles.Enum;

/**
 * Énumération des domaines d'activité possibles pour une demande d'agrément
 */
public enum DomaineActivite {
    RISQUES_COURTS("Risques courts"),
    RISQUES_LONGS("Risques longs"),
    COMBINAISON("Combinaison risques courts et risques longs");

    private final String libelle;

    DomaineActivite(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
