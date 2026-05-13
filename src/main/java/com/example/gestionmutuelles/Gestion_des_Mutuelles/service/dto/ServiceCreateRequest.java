package com.example.gestionmutuelles.Gestion_des_Mutuelles.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class ServiceCreateRequest {

    // Le code est généré automatiquement (SYS-XXX ou PRE-XXX)
    // Ce champ n'est plus utilisé et sera ignoré s'il est fourni
    @Deprecated
    private String code;

    @NotBlank(message = "Le libellé est obligatoire")
    private String libelle;

    private String description;

    // Pour les services standards (créés par admin), ce champ sera true
    // Pour les services mutuelles, ce champ sera false (ou null, défaut à false)
    private Boolean estStandard;

    // ID de la mutuelle (null pour services standards)
    private UUID mutuelleId;

    @NotNull(message = "Le type de service est obligatoire")
    private UUID typeServiceId;

    // Getters & Setters

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getEstStandard() {
        return estStandard;
    }

    public void setEstStandard(Boolean estStandard) {
        this.estStandard = estStandard;
    }

    public UUID getMutuelleId() {
        return mutuelleId;
    }

    public void setMutuelleId(UUID mutuelleId) {
        this.mutuelleId = mutuelleId;
    }

    public UUID getTypeServiceId() {
        return typeServiceId;
    }

    public void setTypeServiceId(UUID typeServiceId) {
        this.typeServiceId = typeServiceId;
    }
}
