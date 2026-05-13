package com.example.gestionmutuelles.Enum;

/**
 * Statut d'une demande d'agrément de mutuelle
 */
public enum StatutDemandeAgrement {
    /**
     * Demande soumise, en attente de traitement par l'admin
     */
    EN_ATTENTE,

    /**
     * Demande en cours d'examen par l'admin
     */
    EN_COURS_EXAMEN,

    /**
     * Demande approuvée - mutuelle agréée
     */
    APPROUVEE,

    /**
     * Demande terminée - immatriculation effectuée
     */
    TERMINEE,

    /**
     * Demande rejetée
     */
    REJETEE,

    /**
     * Documents incomplets - demande de complément
     */
    DOCUMENTS_INCOMPLETS
}
