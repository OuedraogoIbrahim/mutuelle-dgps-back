package com.example.gestionmutuelles.Entity;

import com.example.gestionmutuelles.Enum.StatutActualite;
import com.example.gestionmutuelles.Enum.TypeSoumettant;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Builder.Default;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entité représentant une actualité de mutuelle
 */
@Entity
@Table(name = "actualites")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Actualite {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description; // Texte enrichi (HTML)

    @Column(length = 500)
    private String image; // URL ou chemin de l'image

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Default
    private StatutActualite statut = StatutActualite.BROUILLON;

    @Column(columnDefinition = "TEXT")
    private String motifRejet; // Motif du rejet (nullable, renseigné uniquement si statut = REJETE)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mutuelle_id", nullable = true) // Nullable car l'admin peut créer des actualités sans mutuelle
    private Mutuelle mutuelle;

    // ============ POLYMORPHISME : Soumettant de l'actualité ============
    // Permet à Federation, Union et Structure d'appui de soumettre des actualités

    @Enumerated(EnumType.STRING)
    @Column(name = "type_soumettant", nullable = true)
    private TypeSoumettant typeSoumettant; // ADMIN, MUTUELLE, FEDERATION, UNION, STRUCTURE_APPUI

    @Column(name = "soumettant_id", nullable = true)
    private UUID soumettantId; // ID de l'entité soumettante (Federation, Union ou Structure d'appui)

    @Column(name = "created_by_user_id", nullable = true)
    private UUID createdByUserId; // ID de l'utilisateur qui a créé/soumis l'actualité

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "date_validite")
    private java.time.LocalDate dateValidite; // Date jusqu'à laquelle l'actualité est valide

    // Getters et Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public StatutActualite getStatut() {
        return statut;
    }

    public void setStatut(StatutActualite statut) {
        this.statut = statut;
    }

    public String getMotifRejet() {
        return motifRejet;
    }

    public void setMotifRejet(String motifRejet) {
        this.motifRejet = motifRejet;
    }

    public Mutuelle getMutuelle() {
        return mutuelle;
    }

    public void setMutuelle(Mutuelle mutuelle) {
        this.mutuelle = mutuelle;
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

    public java.time.LocalDate getDateValidite() {
        return dateValidite;
    }

    public void setDateValidite(java.time.LocalDate dateValidite) {
        this.dateValidite = dateValidite;
    }

    public TypeSoumettant getTypeSoumettant() {
        return typeSoumettant;
    }

    public void setTypeSoumettant(TypeSoumettant typeSoumettant) {
        this.typeSoumettant = typeSoumettant;
    }

    public UUID getSoumettantId() {
        return soumettantId;
    }

    public void setSoumettantId(UUID soumettantId) {
        this.soumettantId = soumettantId;
    }

    public UUID getCreatedByUserId() {
        return createdByUserId;
    }

    public void setCreatedByUserId(UUID createdByUserId) {
        this.createdByUserId = createdByUserId;
    }
}
