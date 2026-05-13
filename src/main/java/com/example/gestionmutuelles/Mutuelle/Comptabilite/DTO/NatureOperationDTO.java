package com.example.gestionmutuelles.Mutuelle.Comptabilite.DTO;

import com.example.gestionmutuelles.Enum.SensOperation;

import java.util.UUID;

/**
 * DTO pour le transfert de données d'une NatureOperation
 */
public class NatureOperationDTO {

    private Long id;
    private UUID mutuelleId;
    private String code;
    private String intitule;
    private SensOperation sens;
    private String description;
    private Boolean estActif;

    // ============ Constructeurs ============

    public NatureOperationDTO() {
    }

    public NatureOperationDTO(Long id, String code, String intitule, SensOperation sens) {
        this.id = id;
        this.code = code;
        this.intitule = intitule;
        this.sens = sens;
        this.estActif = true;
    }

    // ============ Getters & Setters ============

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getMutuelleId() {
        return mutuelleId;
    }

    public void setMutuelleId(UUID mutuelleId) {
        this.mutuelleId = mutuelleId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getIntitule() {
        return intitule;
    }

    public void setIntitule(String intitule) {
        this.intitule = intitule;
    }

    public SensOperation getSens() {
        return sens;
    }

    public void setSens(SensOperation sens) {
        this.sens = sens;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getEstActif() {
        return estActif;
    }

    public void setEstActif(Boolean estActif) {
        this.estActif = estActif;
    }
}
