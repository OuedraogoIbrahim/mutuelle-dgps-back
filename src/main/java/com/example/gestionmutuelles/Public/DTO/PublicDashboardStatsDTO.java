package com.example.gestionmutuelles.Public.DTO;

/**
 * DTO contenant les statistiques du portail public
 */
public record PublicDashboardStatsDTO(
        // Mutuelles Communautaires
        long mutuellesCommunautairesAgreees,
        long mutuellesCommunautairesNonAgreees,

        // Mutuelles Professionnelles
        long mutuellesProfessionnellesAgreees,
        long mutuellesProfessionnellesNonAgreees,

        // Fédérations (agrées = numéro d'immatriculation + numéro d'arrêté non null)
        long federationsAgreees,

        // Unions (agrées = numéro d'immatriculation + numéro d'arrêté non null)
        long unionsAgreees,

        // Structures d'appui
        long structuresAppui,

        // Centres de santé
        long centresSante,

        // Documentation
        long documentation) {
}
