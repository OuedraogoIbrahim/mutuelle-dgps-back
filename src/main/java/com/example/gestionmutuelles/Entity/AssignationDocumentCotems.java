package com.example.gestionmutuelles.Entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Lien entre une assignation de dossier COTEMS et un document spécifique
 * Utilisé uniquement quand accesTousDocuments = false
 */
@Entity
@Table(name = "assignation_document_cotems")
public class AssignationDocumentCotems {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignation_dossier_id", nullable = false)
    private AssignationDossierCotems assignationDossier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_agrement_id", nullable = false)
    private DocumentAgrement documentAgrement;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Constructors
    public AssignationDocumentCotems() {
    }

    public AssignationDocumentCotems(AssignationDossierCotems assignationDossier, DocumentAgrement documentAgrement) {
        this.assignationDossier = assignationDossier;
        this.documentAgrement = documentAgrement;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public AssignationDossierCotems getAssignationDossier() {
        return assignationDossier;
    }

    public void setAssignationDossier(AssignationDossierCotems assignationDossier) {
        this.assignationDossier = assignationDossier;
    }

    public DocumentAgrement getDocumentAgrement() {
        return documentAgrement;
    }

    public void setDocumentAgrement(DocumentAgrement documentAgrement) {
        this.documentAgrement = documentAgrement;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
