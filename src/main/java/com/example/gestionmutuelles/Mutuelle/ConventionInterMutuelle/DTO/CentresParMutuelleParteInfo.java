package com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.DTO;

import java.util.List;
import java.util.UUID;

/**
 * DTO représentant les centres de santé d'une mutuelle partenaire
 * avec laquelle on a une convention intermutuelle active
 */
public class CentresParMutuelleParteInfo {

    private UUID mutuelleId;
    private String mutuelleNom;
    private List<CentreSanteParteInfo> centres;

    // Constructeurs
    public CentresParMutuelleParteInfo() {
    }

    public CentresParMutuelleParteInfo(UUID mutuelleId, String mutuelleNom, List<CentreSanteParteInfo> centres) {
        this.mutuelleId = mutuelleId;
        this.mutuelleNom = mutuelleNom;
        this.centres = centres;
    }

    // Getters et Setters
    public UUID getMutuelleId() {
        return mutuelleId;
    }

    public void setMutuelleId(UUID mutuelleId) {
        this.mutuelleId = mutuelleId;
    }

    public String getMutuelleNom() {
        return mutuelleNom;
    }

    public void setMutuelleNom(String mutuelleNom) {
        this.mutuelleNom = mutuelleNom;
    }

    public List<CentreSanteParteInfo> getCentres() {
        return centres;
    }

    public void setCentres(List<CentreSanteParteInfo> centres) {
        this.centres = centres;
    }
}
