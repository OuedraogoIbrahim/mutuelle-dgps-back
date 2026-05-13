package com.example.gestionmutuelles.Entity;

import com.example.gestionmutuelles.Enum.StatutAssignation;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Assignation d'un dossier de demande d'agrément à un utilisateur COTEMS
 * Entité abstraite supportant l'assignation pour Mutuelles, Fédérations et
 * Unions
 */
@Entity
@Table(name = "assignation_dossier_cotems")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class AssignationDossierCotems {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_cotems_id", nullable = false)
    private User utilisateurCotems;

    @Column(name = "peut_faire_synthese", nullable = false)
    private Boolean peutFaireSynthese = false;

    @Column(name = "acces_tous_documents", nullable = false)
    private Boolean accesTousDocuments = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigne_par_id", nullable = false)
    private User assignePar;

    @Column(name = "date_assignation", nullable = false)
    private LocalDateTime dateAssignation;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutAssignation statut = StatutAssignation.ACTIF;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @OneToMany(mappedBy = "assignationDossier", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AssignationDocumentCotems> documentsAutorises = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructors
    public AssignationDossierCotems() {
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public User getUtilisateurCotems() {
        return utilisateurCotems;
    }

    public void setUtilisateurCotems(User utilisateurCotems) {
        this.utilisateurCotems = utilisateurCotems;
    }

    public Boolean getPeutFaireSynthese() {
        return peutFaireSynthese;
    }

    public void setPeutFaireSynthese(Boolean peutFaireSynthese) {
        this.peutFaireSynthese = peutFaireSynthese;
    }

    public Boolean getAccesTousDocuments() {
        return accesTousDocuments;
    }

    public void setAccesTousDocuments(Boolean accesTousDocuments) {
        this.accesTousDocuments = accesTousDocuments;
    }

    public User getAssignePar() {
        return assignePar;
    }

    public void setAssignePar(User assignePar) {
        this.assignePar = assignePar;
    }

    public LocalDateTime getDateAssignation() {
        return dateAssignation;
    }

    public void setDateAssignation(LocalDateTime dateAssignation) {
        this.dateAssignation = dateAssignation;
    }

    public StatutAssignation getStatut() {
        return statut;
    }

    public void setStatut(StatutAssignation statut) {
        this.statut = statut;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public List<AssignationDocumentCotems> getDocumentsAutorises() {
        return documentsAutorises;
    }

    public void setDocumentsAutorises(List<AssignationDocumentCotems> documentsAutorises) {
        this.documentsAutorises = documentsAutorises;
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

    // Helper methods
    public void addDocumentAutorise(AssignationDocumentCotems document) {
        documentsAutorises.add(document);
        document.setAssignationDossier(this);
    }

    public void removeDocumentAutorise(AssignationDocumentCotems document) {
        documentsAutorises.remove(document);
        document.setAssignationDossier(null);
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }

    public void restore() {
        this.deletedAt = null;
    }
}
