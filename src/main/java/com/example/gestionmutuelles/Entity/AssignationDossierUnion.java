package com.example.gestionmutuelles.Entity;

import jakarta.persistence.*;

/**
 * Assignation d'un dossier de demande d'agrément UNION à un utilisateur COTEMS
 */
@Entity
@Table(name = "assignation_dossier_union")
@PrimaryKeyJoinColumn(name = "assignation_id")
public class AssignationDossierUnion extends AssignationDossierCotems {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_union_id", nullable = false)
    private UnionDemandeAgrement demandeAgrement;

    public UnionDemandeAgrement getDemandeAgrement() {
        return demandeAgrement;
    }

    public void setDemandeAgrement(UnionDemandeAgrement demandeAgrement) {
        this.demandeAgrement = demandeAgrement;
    }
}
