package com.example.gestionmutuelles.Entity;

import com.example.gestionmutuelles.Enum.StatutDemandeAgrement;
import com.example.gestionmutuelles.Enum.TypeMutuelle;
import com.example.gestionmutuelles.Enum.DomaineActivite;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entité représentant une demande d'agrément pour une mutuelle
 * Contient tous les champs nécessaires pour créer une mutuelle une fois
 * approuvée
 */
@Entity
@Table(name = "demandes_agrement", indexes = {
        @Index(name = "idx_demande_agrement_code", columnList = "code"),
        @Index(name = "idx_demande_agrement_statut", columnList = "statut"),
        @Index(name = "idx_demande_agrement_email", columnList = "email_contact"),
        @Index(name = "idx_demande_agrement_date_soumission", columnList = "date_soumission")
})
public class DemandeAgrement {

    @Id
    @GeneratedValue
    private UUID id;

    // ============ INFORMATIONS DE BASE ============

    @Column(nullable = false, length = 50)
    private String code;

    @Column(nullable = false, length = 200)
    private String nom;

    @Column(length = 50)
    private String abbreviation;

    @Column(name = "email_contact", nullable = false, length = 100)
    private String emailContact;

    @Column(columnDefinition = "TEXT")
    private String adresse;

    @Column(length = 20)
    private String telephone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeMutuelle type;

    // ============ LOCALISATION ============

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "region_id", nullable = false)
    private Region region;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "province_id")
    private Province province;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commune_id")
    private Commune commune;

    // ============ UNION & FEDERATION (optionnel) ============

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "union_id")
    private Union union;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "federation_id")
    private Federation federation;

    @Enumerated(EnumType.STRING)
    @Column(name = "domaine_activite", nullable = true, length = 50)
    private DomaineActivite domaineActivite;

    // ============ PARAMÈTRES FINANCIERS ============

    @Column(name = "montant_cotisation", precision = 10, scale = 2, nullable = false)
    private BigDecimal montantCotisation;

    // ============ PARAMÈTRES DE GESTION ============

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "structure_accompagnement_id")
    private StructureAccompagnement structureAccompagnement;

    @Column(name = "duree_observation_mois")
    private Integer dureeObservationMois;

    @Column(name = "alerte_nombre_contact")
    private Integer alerteNombreContact;

    @Column(name = "alerte_nombre_mandat_par_personne")
    private Integer alerteNombreMandatParPersonne = 2;

    @Column(name = "alerte_duree_penalite_jours")
    private Integer alerteDureePenaliteJours;

    // ============ DOCUMENTS JOINTS ============

    @OneToMany(mappedBy = "demandeAgrement", cascade = CascadeType.ALL, orphanRemoval = true)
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

    @Column(name = "numero_immatriculation", length = 50)
    private String numeroImmatriculation;

    // ============ GESTION DU RÉCÉPISSÉ ============

    @Column(name = "recipisse_envoye", nullable = false)
    private Boolean recipisseEnvoye = false;

    // ============ ARTICLE & SIGNATURE ============

    @Column(name = "numero_article", length = 100)
    private String numeroArticle;

    @Column(name = "date_signature")
    private LocalDate dateSignature;

    @Column(name = "numero_arrete", length = 100)
    private String numeroArrete;

    // ============ LIEN VERS LA MUTUELLE CRÉÉE ============

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mutuelle_id")
    private Mutuelle mutuelleCreee;

    // ============ AUDIT ============

    @Column(name = "date_creation", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "date_modification", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
        dateSoumission = createdAt;
        if (statut == null) {
            statut = StatutDemandeAgrement.EN_ATTENTE;
        }
        if (alerteNombreMandatParPersonne == null) {
            alerteNombreMandatParPersonne = 2;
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

    public String getAbbreviation() {
        return abbreviation;
    }

    public void setAbbreviation(String abbreviation) {
        this.abbreviation = abbreviation;
    }

    public String getEmailContact() {
        return emailContact;
    }

    public void setEmailContact(String emailContact) {
        this.emailContact = emailContact;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public TypeMutuelle getType() {
        return type;
    }

    public void setType(TypeMutuelle type) {
        this.type = type;
    }

    public Region getRegion() {
        return region;
    }

    public void setRegion(Region region) {
        this.region = region;
    }

    public Province getProvince() {
        return province;
    }

    public void setProvince(Province province) {
        this.province = province;
    }

    public Commune getCommune() {
        return commune;
    }

    public void setCommune(Commune commune) {
        this.commune = commune;
    }

    public Union getUnion() {
        return union;
    }

    public void setUnion(Union union) {
        this.union = union;
    }

    public Federation getFederation() {
        return federation;
    }

    public void setFederation(Federation federation) {
        this.federation = federation;
    }

    public DomaineActivite getDomaineActivite() {
        return domaineActivite;
    }

    public void setDomaineActivite(DomaineActivite domaineActivite) {
        this.domaineActivite = domaineActivite;
    }

    public BigDecimal getMontantCotisation() {
        return montantCotisation;
    }

    public void setMontantCotisation(BigDecimal montantCotisation) {
        this.montantCotisation = montantCotisation;
    }

    public StructureAccompagnement getStructureAccompagnement() {
        return structureAccompagnement;
    }

    public void setStructureAccompagnement(StructureAccompagnement structureAccompagnement) {
        this.structureAccompagnement = structureAccompagnement;
    }

    public Integer getDureeObservationMois() {
        return dureeObservationMois;
    }

    public void setDureeObservationMois(Integer dureeObservationMois) {
        this.dureeObservationMois = dureeObservationMois;
    }

    public Integer getAlerteNombreContact() {
        return alerteNombreContact;
    }

    public void setAlerteNombreContact(Integer alerteNombreContact) {
        this.alerteNombreContact = alerteNombreContact;
    }

    public Integer getAlerteNombreMandatParPersonne() {
        return alerteNombreMandatParPersonne;
    }

    public void setAlerteNombreMandatParPersonne(Integer alerteNombreMandatParPersonne) {
        this.alerteNombreMandatParPersonne = alerteNombreMandatParPersonne;
    }

    public Integer getAlerteDureePenaliteJours() {
        return alerteDureePenaliteJours;
    }

    public void setAlerteDureePenaliteJours(Integer alerteDureePenaliteJours) {
        this.alerteDureePenaliteJours = alerteDureePenaliteJours;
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

    public String getNumeroImmatriculation() {
        return numeroImmatriculation;
    }

    public void setNumeroImmatriculation(String numeroImmatriculation) {
        this.numeroImmatriculation = numeroImmatriculation;
    }

    public Mutuelle getMutuelleCreee() {
        return mutuelleCreee;
    }

    public void setMutuelleCreee(Mutuelle mutuelleCreee) {
        this.mutuelleCreee = mutuelleCreee;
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

    public String getNumeroArrete() {
        return numeroArrete;
    }

    public void setNumeroArrete(String numeroArrete) {
        this.numeroArrete = numeroArrete;
    }
}
