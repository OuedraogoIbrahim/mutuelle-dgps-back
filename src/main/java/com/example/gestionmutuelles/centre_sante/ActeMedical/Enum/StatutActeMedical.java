package com.example.gestionmutuelles.centre_sante.ActeMedical.Enum;

/**
 * Statuts possibles d'un acte médical
 */
public enum StatutActeMedical {
    EN_ATTENTE, // En attente de validation
    VALIDE, // Validé par la mutuelle
    REJETE, // Rejeté par la mutuelle
    REMBOURSE // Remboursé
}
