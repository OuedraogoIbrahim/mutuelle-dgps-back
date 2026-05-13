package com.example.gestionmutuelles.Mutuelle.Service.dto;

import com.example.gestionmutuelles.Enum.StatutMutuelle;

import java.time.LocalDateTime;
import java.util.UUID;

public class ServiceMutuelleDTO {

    private String id;
    private String code;
    private String libelle;
    private String description;
    private Boolean estStandard;
    private String packNom;
    private UUID mutuelleId;
    private UUID typeServiceId;
    private String typeServiceCode;
    private String typeServiceLibelle;
    private StatutMutuelle statut;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime derniereModification;

    // Getters & Setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public String getPackNom() {
        return packNom;
    }

    public void setPackNom(String packNom) {
        this.packNom = packNom;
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

    public String getTypeServiceCode() {
        return typeServiceCode;
    }

    public void setTypeServiceCode(String typeServiceCode) {
        this.typeServiceCode = typeServiceCode;
    }

    public String getTypeServiceLibelle() {
        return typeServiceLibelle;
    }

    public void setTypeServiceLibelle(String typeServiceLibelle) {
        this.typeServiceLibelle = typeServiceLibelle;
    }

    public StatutMutuelle getStatut() {
        return statut;
    }

    public void setStatut(StatutMutuelle statut) {
        this.statut = statut;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getDerniereModification() {
        return derniereModification;
    }

    public void setDerniereModification(LocalDateTime derniereModification) {
        this.derniereModification = derniereModification;
    }
}
