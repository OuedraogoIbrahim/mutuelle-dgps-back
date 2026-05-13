package com.example.gestionmutuelles.Mutuelle.Parrain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * DTO pour retirer un ou plusieurs filleuls d'un parrain
 */
public class RetirerFilleulsDTO {

    @NotEmpty(message = "La liste des filleuls ne peut pas être vide")
    private List<FilleulARetirer> filleuls;

    public RetirerFilleulsDTO() {
    }

    public List<FilleulARetirer> getFilleuls() {
        return filleuls;
    }

    public void setFilleuls(List<FilleulARetirer> filleuls) {
        this.filleuls = filleuls;
    }

    /**
     * Représente un filleul à retirer
     */
    public static class FilleulARetirer {

        @NotNull(message = "Le type de filleul est obligatoire")
        private TypeFilleul type;

        @NotNull(message = "L'ID du filleul est obligatoire")
        private UUID filleulId;

        public FilleulARetirer() {
        }

        public TypeFilleul getType() {
            return type;
        }

        public void setType(TypeFilleul type) {
            this.type = type;
        }

        public UUID getFilleulId() {
            return filleulId;
        }

        public void setFilleulId(UUID filleulId) {
            this.filleulId = filleulId;
        }
    }

    /**
     * Type de filleul à retirer
     */
    public enum TypeFilleul {
        ADHERENT,
        PERSONNE_A_CHARGE
    }
}
