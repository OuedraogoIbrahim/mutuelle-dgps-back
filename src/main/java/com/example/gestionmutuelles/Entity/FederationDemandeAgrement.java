package com.example.gestionmutuelles.Entity;

import com.example.gestionmutuelles.Enum.StatutDemandeAgrement;
import com.example.gestionmutuelles.Enum.DomaineActivite;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entité représentant une demande d'agrément pour une fédération
 * Contient tous les champs nécessaires pour créer une fédération une fois
 * approuvée
 */
@Entity
@Table(name = "federations_demandes_agrement", indexes = {
        @Index(name = "idx_fed_demande_code", columnList = "code"),
        @Index(name = "idx_fed_demande_statut", columnList = "statut"),
        @Index(name = "idx_fed_demande_email", columnList = "email"),
        @Index(name = "idx_fed_demande_date_soumission", columnList = "date_soumission")
})
public class FederationDemandeAgrement {

    @Id
    @GeneratedValue
    private UUID id;

    // ============ INFORMATIONS DE BASE (Federation) ============

    @Column(nullable = false, length = 50)
    private String code;

    @Column(nullable = false)
    private String nom;

    private String sigle;

    @Column(nullable = false, length = 100)
    private String email;

    @Column(columnDefinition = "TEXT")
    private String adresse;

    private String siege;

    @Column(length = 20)
    private String telephone;

    private String nomPresident;

    private String prenomPresident;

    private String telephonePresident;

    private String numeroImmatriculation;

    private String numeroArrete;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "domaine_activite", nullable = true, length = 50)
    private DomaineActivite domaineActivite;

    // ============ DOCUMENTS JOINTS ============

    @OneToMany(mappedBy = "federationDemandeAgrement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DocumentAgrement> documents = new ArrayList<>();

    // ============ STATUT ET TRAITEMENT ============

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutDemandeAgrement statut = StatutDemandeAgrement.EN_ATTENTE;

    @Column(name = "date_soumission", nullable = false, updatable = false)
    private Instant dateSoumission;

    @Column(name = "date_traitement")
    private Instant dateTraitement;

    @Column(name = "date_approbation")
    private Instant dateApprobation;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "traite_par_user_id")
    private User traitePar;

    @Column(columnDefinition = "TEXT")
    private String commentaireAdmin;

    @Column(columnDefinition = "TEXT")
    private String motifRejet;

    // ============ GESTION DU RÉCÉPISSÉ ============

    @Column(name = "recipisse_envoye", nullable = false)
    private Boolean recipisseEnvoye = false;

    // ============ ARTICLE & SIGNATURE ============

    @Column(name = "numero_article", length = 100)
    private String numeroArticle;

    @Column(name = "date_signature")
    private LocalDate dateSignature;

    // ============ LIEN VERS LA FÉDÉRATION CRÉÉE ============

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "federation_id")
    private Federation federationCreee;

    // ============ AUDIT ============

    @Column(name = "date_creation", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "date_modification", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
        dateSoumission = now;
        if (statut == null) {
            statut = StatutDemandeAgrement.EN_ATTENTE;
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    // ============ GETTERS & SETTERS ============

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

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getSigle() {
        return sigle;
    }

    public void setSigle(String sigle) {
        this.sigle = sigle;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getSiege() {
        return siege;
    }

    public void setSiege(String siege) {
        this.siege = siege;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getNomPresident() {
        return nomPresident;
    }

    public void setNomPresident(String nomPresident) {
        this.nomPresident = nomPresident;
    }

    public String getPrenomPresident() {
        return prenomPresident;
    }

    public void setPrenomPresident(String prenomPresident) {
        this.prenomPresident = prenomPresident;
    }

    public String getTelephonePresident() {
        return telephonePresident;
    }

    public void setTelephonePresident(String telephonePresident) {
        this.telephonePresident = telephonePresident;
    }

    public String getNumeroImmatriculation() {
        return numeroImmatriculation;
    }

    public void setNumeroImmatriculation(String numeroImmatriculation) {
        this.numeroImmatriculation = numeroImmatriculation;
    }

    public String getNumeroArrete() {
        return numeroArrete;
    }

    public void setNumeroArrete(String numeroArrete) {
        this.numeroArrete = numeroArrete;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public DomaineActivite getDomaineActivite() {
        return domaineActivite;
    }

    public void setDomaineActivite(DomaineActivite domaineActivite) {
        this.domaineActivite = domaineActivite;
    }

    public List<DocumentAgrement> getDocuments() {
        return documents;
    }

    public void setDocuments(List<DocumentAgrement> documents) {
        this.documents = documents;
    }

    public StatutDemandeAgrement getStatut() {
        return statut;
    }

    public void setStatut(StatutDemandeAgrement statut) {
        this.statut = statut;
    }

    public Instant getDateSoumission() {
        return dateSoumission;
    }

    public void setDateSoumission(Instant dateSoumission) {
        this.dateSoumission = dateSoumission;
    }

    public Instant getDateTraitement() {
        return dateTraitement;
    }

    public void setDateTraitement(Instant dateTraitement) {
        this.dateTraitement = dateTraitement;
    }

    public Instant getDateApprobation() {
        return dateApprobation;
    }

    public void setDateApprobation(Instant dateApprobation) {
        this.dateApprobation = dateApprobation;
    }

    public User getTraitePar() {
        return traitePar;
    }

    public void setTraitePar(User traitePar) {
        this.traitePar = traitePar;
    }

    public String getCommentaireAdmin() {
        return commentaireAdmin;
    }

    public void setCommentaireAdmin(String commentaireAdmin) {
        this.commentaireAdmin = commentaireAdmin;
    }

    public String getMotifRejet() {
        return motifRejet;
    }

    public void setMotifRejet(String motifRejet) {
        this.motifRejet = motifRejet;
    }

    public Federation getFederationCreee() {
        return federationCreee;
    }

    public void setFederationCreee(Federation federationCreee) {
        this.federationCreee = federationCreee;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Boolean getRecipisseEnvoye() {
        return recipisseEnvoye;
    }

    public void setRecipisseEnvoye(Boolean recipisseEnvoye) {
        this.recipisseEnvoye = recipisseEnvoye;
    }

    public String getNumeroArticle() {
        return numeroArticle;
    }

    public void setNumeroArticle(String numeroArticle) {
        this.numeroArticle = numeroArticle;
    }

    public LocalDate getDateSignature() {
        return dateSignature;
    }

    public void setDateSignature(LocalDate dateSignature) {
        this.dateSignature = dateSignature;
    }
}
