package com.example.gestionmutuelles.Entity;

import com.example.gestionmutuelles.Enum.StatutUser;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_user_username", columnList = "username"),
        @Index(name = "idx_user_email", columnList = "email"),
        @Index(name = "idx_user_role", columnList = "role_id"),
        @Index(name = "idx_user_mutuelle", columnList = "mutuelle_id"),
        @Index(name = "idx_user_centre", columnList = "centre_sante_id"),
        @Index(name = "idx_user_federation", columnList = "federation_id"),
        @Index(name = "idx_user_union", columnList = "union_id"),
        @Index(name = "idx_user_structure_appui", columnList = "structure_appui_id"),
        @Index(name = "idx_user_statut", columnList = "statut")
})
public class User {
    @Id
    private UUID id;

    @Column(nullable = false, length = 50, unique = true)
    private String username;

    @Column(nullable = false, length = 100, unique = true)
    private String email;

    @JsonIgnore
    @Column(nullable = false, length = 255)
    private String passwordHash;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 100)
    private String prenom;

    @Column(length = 20)
    private String telephone;

    @Column(length = 500)
    private String photoUrl;

    @ManyToOne
    @JoinColumn(name = "role_id")
    private Role role;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mutuelle_id")
    private Mutuelle mutuelle;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "centre_sante_id")
    private CentreSante centreSante;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "federation_id")
    private Federation federation;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "union_id")
    private Union union;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "structure_appui_id")
    private StructureAccompagnement structureAppui;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutUser statut;

    private LocalDateTime derniereConnexion;
    private LocalDateTime dateCreationCompte = LocalDateTime.now();

    @Column(nullable = false)
    private Boolean emailVerifie = false;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Getters et Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Mutuelle getMutuelle() {
        return mutuelle;
    }

    public void setMutuelle(Mutuelle mutuelle) {
        this.mutuelle = mutuelle;
    }

    public CentreSante getCentreSante() {
        return centreSante;
    }

    public void setCentreSante(CentreSante centreSante) {
        this.centreSante = centreSante;
    }

    public Federation getFederation() {
        return federation;
    }

    public void setFederation(Federation federation) {
        this.federation = federation;
    }

    public Union getUnion() {
        return union;
    }

    public void setUnion(Union union) {
        this.union = union;
    }

    public StructureAccompagnement getStructureAppui() {
        return structureAppui;
    }

    public void setStructureAppui(StructureAccompagnement structureAppui) {
        this.structureAppui = structureAppui;
    }

    // Helper methods pour compatibilité
    public UUID getMutuelleId() {
        return mutuelle != null ? mutuelle.getId() : null;
    }

    public void setMutuelleId(UUID mutuelleId) {
        if (mutuelleId != null) {
            this.mutuelle = new Mutuelle();
            this.mutuelle.setId(mutuelleId);
        } else {
            this.mutuelle = null;
        }
    }

    public UUID getCentreSanteId() {
        return centreSante != null ? centreSante.getId() : null;
    }

    public void setCentreSanteId(UUID centreSanteId) {
        if (centreSanteId != null) {
            CentreSante cs = new CentreSante();
            cs.setId(centreSanteId);
            this.centreSante = cs;
        } else {
            this.centreSante = null;
        }
    }

    public UUID getFederationId() {
        return federation != null ? federation.getId() : null;
    }

    public void setFederationId(UUID federationId) {
        if (federationId != null) {
            Federation fed = new Federation();
            fed.setId(federationId);
            this.federation = fed;
        } else {
            this.federation = null;
        }
    }

    public UUID getUnionId() {
        return union != null ? union.getId() : null;
    }

    public void setUnionId(UUID unionId) {
        if (unionId != null) {
            Union u = new Union();
            u.setId(unionId);
            this.union = u;
        } else {
            this.union = null;
        }
    }

    public UUID getStructureAppuiId() {
        return structureAppui != null ? structureAppui.getId() : null;
    }

    public void setStructureAppuiId(UUID structureAppuiId) {
        if (structureAppuiId != null) {
            StructureAccompagnement sa = new StructureAccompagnement();
            sa.setId(structureAppuiId);
            this.structureAppui = sa;
        } else {
            this.structureAppui = null;
        }
    }

    public StatutUser getStatut() {
        return statut;
    }

    public void setStatut(StatutUser statut) {
        this.statut = statut;
    }

    public LocalDateTime getDerniereConnexion() {
        return derniereConnexion;
    }

    public void setDerniereConnexion(LocalDateTime derniereConnexion) {
        this.derniereConnexion = derniereConnexion;
    }

    public LocalDateTime getDateCreationCompte() {
        return dateCreationCompte;
    }

    public void setDateCreationCompte(LocalDateTime dateCreationCompte) {
        this.dateCreationCompte = dateCreationCompte;
    }

    public Boolean getEmailVerifie() {
        return emailVerifie;
    }

    public void setEmailVerifie(Boolean emailVerifie) {
        this.emailVerifie = emailVerifie;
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
