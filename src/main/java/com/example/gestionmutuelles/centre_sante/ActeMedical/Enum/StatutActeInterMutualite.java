package com.example.gestionmutuelles.centre_sante.ActeMedical.Enum;

/**
 * Statuts possibles d'un acte médical inter-mutuelle
 * Utilise les mêmes statuts que les actes réguliers
 */
public enum StatutActeInterMutualite {
    EN_ATTENTE, // En attente de traitement/bordereau
    VALIDE, // Validé et prêt à être regroupé en bordereau
    REJETE, // Rejeté
    REMBOURSE // Remboursé via un bordereau inter-mutuelle
}
