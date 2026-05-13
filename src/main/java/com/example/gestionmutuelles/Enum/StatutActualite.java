package com.example.gestionmutuelles.Enum;

/**
 * Statut d'une actualité
 */
public enum StatutActualite {
    BROUILLON, // Créé mais non soumis
    SOUMIS, // Soumis pour validation
    PUBLIE, // Publié et visible
    REJETE, // Rejeté par l'admin
    ARCHIVE // Archivé
}
