package com.example.gestionmutuelles.Entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "types_services", indexes = {
        @Index(name = "idx_type_service_code", columnList = "code"),
        @Index(name = "idx_type_service_mutuelle", columnList = "mutuelle_id"),
        @Index(name = "idx_type_service_deleted", columnList = "deleted_at")
})
public class TypeService {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 50)
    private String code; // Format: TS-001, TS-002, etc.

    @Column(nullable = false, length = 200)
    private String libelle;

    @Column(name = "mutuelle_id", nullable = false)
    private UUID mutuelleId;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructeurs
    public TypeService() {
    }

    public TypeService(String code, String libelle, UUID mutuelleId) {
        this.code = code;
        this.libelle = libelle;
        this.mutuelleId = mutuelleId;
    }

    // Getters et Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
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

    public UUID getMutuelleId() {
        return mutuelleId;
    }

    public void setMutuelleId(UUID mutuelleId) {
        this.mutuelleId = mutuelleId;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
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
}
