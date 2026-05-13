package com.example.gestionmutuelles.centre_sante.ActeMedical.Enum;

/**
 * Statuts possibles d'un bordereau
 */
public enum StatutBordereau {
    BROUILLON, // Bordereau créé mais non envoyé
    SOUMIS, // Bordereau soumis par la mutuelle (workflow mutuelle uniquement)
    ENVOYE, // Bordereau envoyé à la mutuelle (workflow centre uniquement)
    VALIDE, // Bordereau validé par la mutuelle
    REJETE, // Bordereau rejeté par la mutuelle
    PARTIELLEMENT_PAYE, // Bordereau partiellement payé
    REMBOURSE // Bordereau complètement remboursé
}
