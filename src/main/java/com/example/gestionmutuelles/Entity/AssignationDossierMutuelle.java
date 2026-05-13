package com.example.gestionmutuelles.Entity;

import jakarta.persistence.*;

/**
 * Assignation d'un dossier de demande d'agrément MUTUELLE à un utilisateur
 * COTEMS
 */
@Entity
@Table(name = "assignation_dossier_mutuelle")
@PrimaryKeyJoinColumn(name = "assignation_id")
public class AssignationDossierMutuelle extends AssignationDossierCotems {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_agrement_id", nullable = false)
    private DemandeAgrement demandeAgrement;

    public DemandeAgrement getDemandeAgrement() {
        return demandeAgrement;
    }

    public void setDemandeAgrement(DemandeAgrement demandeAgrement) {
        this.demandeAgrement = demandeAgrement;
    }
}
