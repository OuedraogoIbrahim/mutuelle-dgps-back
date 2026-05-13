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
 * Entité représentant une demande d'agrément pour une union
 * Contient tous les champs nécessaires pour créer une union une fois
 * approuvée
 */
@Entity
@Table(name = "unions_demandes_agrement", indexes = {
        @Index(name = "idx_union_demande_code", columnList = "code"),
        @Index(name = "idx_union_demande_statut", columnList = "statut"),
        @Index(name = "idx_union_demande_email", columnList = "email"),
        @Index(name = "idx_union_demande_region_id", columnList = "region_id"),
        @Index(name = "idx_union_demande_federation_id", columnList = "federation_id"),
        @Index(name = "idx_union_demande_date_soumission", columnList = "date_soumission")
})
public class UnionDemandeAgrement {

    @Id
    @GeneratedValue
    private UUID id;

    // ============ INFORMATIONS DE BASE (Union) ============

    @Column(nullable = false, length = 50)
    private String code;

    @Column(nullable = false)
    private String intitule;

    private String abreviation;

    @Column(name = "region_id", nullable = false)
    private UUID regionId;

    @Column(name = "federation_id")
    private UUID federationId;

    @Column(length = 20)
    private String telephone;

    @Column(nullable = false, length = 100)
    private String email;

    private String numeroImmatriculation;

    private String numeroArrete;

    @Column(columnDefinition = "TEXT")
    private String adresse;

    @Column(nullable = false)
    private Boolean statut = true;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "domaine_activite", nullable = true, length = 50)
    private DomaineActivite domaineActivite;

    // ============ DOCUMENTS JOINTS ============

    @OneToMany(mappedBy = "unionDemandeAgrement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DocumentAgrement> documents = new ArrayList<>();

    // ============ STATUT ET TRAITEMENT ============

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutDemandeAgrement demandeStatut = StatutDemandeAgrement.EN_ATTENTE;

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

    // ============ LIEN VERS L'UNION CRÉÉE ============

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "union_id")
    private Union unionCreee;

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
        if (demandeStatut == null) {
            demandeStatut = StatutDemandeAgrement.EN_ATTENTE;
        }
        if (statut == null) {
            statut = true;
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

    public String getIntitule() {
        return intitule;
    }

    public void setIntitule(String intitule) {
        this.intitule = intitule;
    }

    public String getAbreviation() {
        return abreviation;
    }

    public void setAbreviation(String abreviation) {
        this.abreviation = abreviation;
    }

    public UUID getRegionId() {
        return regionId;
    }

    public void setRegionId(UUID regionId) {
        this.regionId = regionId;
    }

    public UUID getFederationId() {
        return federationId;
    }

    public void setFederationId(UUID federationId) {
        this.federationId = federationId;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public Boolean getStatut() {
        return statut;
    }

    public void setStatut(Boolean statut) {
        this.statut = statut;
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

    public StatutDemandeAgrement getDemandeStatut() {
        return demandeStatut;
    }

    public void setDemandeStatut(StatutDemandeAgrement demandeStatut) {
        this.demandeStatut = demandeStatut;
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

    public Union getUnionCreee() {
        return unionCreee;
    }

    public void setUnionCreee(Union unionCreee) {
        this.unionCreee = unionCreee;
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
