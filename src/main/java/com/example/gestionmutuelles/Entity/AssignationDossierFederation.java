package com.example.gestionmutuelles.Entity;

import jakarta.persistence.*;

/**
 * Assignation d'un dossier de demande d'agrément FEDERATION à un utilisateur
 * COTEMS
 */
@Entity
@Table(name = "assignation_dossier_federation")
@PrimaryKeyJoinColumn(name = "assignation_id")
public class AssignationDossierFederation extends AssignationDossierCotems {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_federation_id", nullable = false)
    private FederationDemandeAgrement demandeAgrement;

    public FederationDemandeAgrement getDemandeAgrement() {
        return demandeAgrement;
    }

    public void setDemandeAgrement(FederationDemandeAgrement demandeAgrement) {
        this.demandeAgrement = demandeAgrement;
    }
}
