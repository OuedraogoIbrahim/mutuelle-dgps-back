package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO;

import com.example.gestionmutuelles.Enum.StatutDemandeAgrement;
import com.example.gestionmutuelles.Enum.TypeMutuelle;
import com.example.gestionmutuelles.Enum.DomaineActivite;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * DTO de réponse pour une demande d'agrément
 */
public class DemandeAgrementResponse {

    private UUID id;
    private String code;
    private String nom;
    private String abbreviation;
    private String emailContact;
    private String adresse;
    private String telephone;
    private TypeMutuelle type;
    private BigDecimal montantCotisation;

    // Localisation
    private LocalisationInfo region;
    private LocalisationInfo province;
    private LocalisationInfo commune;

    // Union
    private UnionInfo union;

    // Domaine d'activité
    private DomaineActivite domaineActivite;

    // Structure accompagnement
    private StructureInfo structureAccompagnement;

    // Paramètres
    private Integer dureeObservationMois;
    private Integer alerteNombreContact;
    private Integer alerteNombreMandatParPersonne;
    private Integer alerteDureePenaliteJours;

    // Documents
    private List<DocumentInfo> documents;

    // Membres du Bureau
    private List<MembreBureauInfo> membresBureau;

    // Statut et traitement
    private StatutDemandeAgrement statut;
    private Instant dateSoumission;
    private Instant dateTraitement;
    private Instant dateApprobation;
    private UserInfo traitePar;
    private String commentaireAdmin;
    private String motifRejet;

    // Mutuelle créée
    private UUID mutuelleCreeeId;

    // Audit
    private Instant createdAt;
    private Instant updatedAt;

    // ============ CHAMPS SUPPLÉMENTAIRES ============
    // Pour les fédérations
    private String siege;
    private String nomPresident;
    private String prenomPresident;
    private String telephonePresident;
    private String numeroImmatriculation;
    private String numeroArrete;
    private String numeroArticle;
    private LocalDate dateSignature;
    private String description;

    // Pour les unions
    private String regionNom;
    private String federationNom;

    // ============ NESTED CLASSES ============

    public static class LocalisationInfo {
        private UUID id;
        private String nom;
        private String code;

        public LocalisationInfo() {
        }

        public LocalisationInfo(UUID id, String nom, String code) {
            this.id = id;
            this.nom = nom;
            this.code = code;
        }

        public UUID getId() {
            return id;
        }

        public void setId(UUID id) {
            this.id = id;
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }
    }

    public static class UnionInfo {
        private UUID id;
        private String nom;
        private String code;

        public UnionInfo() {
        }

        public UnionInfo(UUID id, String nom, String code) {
            this.id = id;
            this.nom = nom;
            this.code = code;
        }

        public UUID getId() {
            return id;
        }

        public void setId(UUID id) {
            this.id = id;
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }
    }

    public static class StructureInfo {
        private UUID id;
        private String nom;

        public StructureInfo() {
        }

        public StructureInfo(UUID id, String nom) {
            this.id = id;
            this.nom = nom;
        }

        public UUID getId() {
            return id;
        }

        public void setId(UUID id) {
            this.id = id;
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }
    }

    public static class DocumentInfo {
        private UUID id;
        private String typeDocument;
        private String typeDocumentDescription;
        private String nomFichier;
        private String cheminFichier;
        private String typeMime;
        private Long tailleFichier;
        private Boolean estValide;
        private String commentaireAdmin;
        private Instant dateUpload;
        private Instant dateValidation;
        private String urlTelechargement;

        // Getters & Setters
        public UUID getId() {
            return id;
        }

        public void setId(UUID id) {
            this.id = id;
        }

        public String getTypeDocument() {
            return typeDocument;
        }

        public void setTypeDocument(String typeDocument) {
            this.typeDocument = typeDocument;
        }

        public String getTypeDocumentDescription() {
            return typeDocumentDescription;
        }

        public void setTypeDocumentDescription(String typeDocumentDescription) {
            this.typeDocumentDescription = typeDocumentDescription;
        }

        public String getNomFichier() {
            return nomFichier;
        }

        public void setNomFichier(String nomFichier) {
            this.nomFichier = nomFichier;
        }

        public String getCheminFichier() {
            return cheminFichier;
        }

        public void setCheminFichier(String cheminFichier) {
            this.cheminFichier = cheminFichier;
        }

        public String getTypeMime() {
            return typeMime;
        }

        public void setTypeMime(String typeMime) {
            this.typeMime = typeMime;
        }

        public Long getTailleFichier() {
            return tailleFichier;
        }

        public void setTailleFichier(Long tailleFichier) {
            this.tailleFichier = tailleFichier;
        }

        public Boolean getEstValide() {
            return estValide;
        }

        public void setEstValide(Boolean estValide) {
            this.estValide = estValide;
        }

        public String getCommentaireAdmin() {
            return commentaireAdmin;
        }

        public void setCommentaireAdmin(String commentaireAdmin) {
            this.commentaireAdmin = commentaireAdmin;
        }

        public Instant getDateUpload() {
            return dateUpload;
        }

        public void setDateUpload(Instant dateUpload) {
            this.dateUpload = dateUpload;
        }

        public Instant getDateValidation() {
            return dateValidation;
        }

        public void setDateValidation(Instant dateValidation) {
            this.dateValidation = dateValidation;
        }

        public String getUrlTelechargement() {
            return urlTelechargement;
        }

        public void setUrlTelechargement(String urlTelechargement) {
            this.urlTelechargement = urlTelechargement;
        }
    }

    public static class MembreBureauInfo {
        private UUID id;
        private String nom;
        private String prenom;
        private String telephone;
        private String fonction;
        private String type;
        private String urlCassierJudiciaire;
        private Boolean appartientConseilAdministration;

        public MembreBureauInfo() {
        }

        public MembreBureauInfo(UUID id, String nom, String prenom, String telephone,
                String fonction, String type, String urlCassierJudiciaire, Boolean appartientConseilAdministration) {
            this.id = id;
            this.nom = nom;
            this.prenom = prenom;
            this.telephone = telephone;
            this.fonction = fonction;
            this.type = type;
            this.urlCassierJudiciaire = urlCassierJudiciaire;
            this.appartientConseilAdministration = appartientConseilAdministration;
        }

        public UUID getId() {
            return id;
        }

        public void setId(UUID id) {
            this.id = id;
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

        public String getFonction() {
            return fonction;
        }

        public void setFonction(String fonction) {
            this.fonction = fonction;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getUrlCassierJudiciaire() {
            return urlCassierJudiciaire;
        }

        public void setUrlCassierJudiciaire(String urlCassierJudiciaire) {
            this.urlCassierJudiciaire = urlCassierJudiciaire;
        }

        public Boolean getAppartientConseilAdministration() {
            return appartientConseilAdministration;
        }

        public void setAppartientConseilAdministration(Boolean appartientConseilAdministration) {
            this.appartientConseilAdministration = appartientConseilAdministration;
        }
    }

    public static class UserInfo {
        private UUID id;
        private String username;
        private String nom;
        private String prenom;

        public UserInfo() {
        }

        public UserInfo(UUID id, String username, String nom, String prenom) {
            this.id = id;
            this.username = username;
            this.nom = nom;
            this.prenom = prenom;
        }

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
    }

    // ============ MAIN GETTERS & SETTERS ============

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

    public BigDecimal getMontantCotisation() {
        return montantCotisation;
    }

    public void setMontantCotisation(BigDecimal montantCotisation) {
        this.montantCotisation = montantCotisation;
    }

    public LocalisationInfo getRegion() {
        return region;
    }

    public void setRegion(LocalisationInfo region) {
        this.region = region;
    }

    public LocalisationInfo getProvince() {
        return province;
    }

    public void setProvince(LocalisationInfo province) {
        this.province = province;
    }

    public LocalisationInfo getCommune() {
        return commune;
    }

    public void setCommune(LocalisationInfo commune) {
        this.commune = commune;
    }

    public UnionInfo getUnion() {
        return union;
    }

    public void setUnion(UnionInfo union) {
        this.union = union;
    }

    public DomaineActivite getDomaineActivite() {
        return domaineActivite;
    }

    public void setDomaineActivite(DomaineActivite domaineActivite) {
        this.domaineActivite = domaineActivite;
    }

    public StructureInfo getStructureAccompagnement() {
        return structureAccompagnement;
    }

    public void setStructureAccompagnement(StructureInfo structureAccompagnement) {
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

    public List<DocumentInfo> getDocuments() {
        return documents;
    }

    public void setDocuments(List<DocumentInfo> documents) {
        this.documents = documents;
    }

    public List<MembreBureauInfo> getMembresBureau() {
        return membresBureau;
    }

    public void setMembresBureau(List<MembreBureauInfo> membresBureau) {
        this.membresBureau = membresBureau;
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

    public UserInfo getTraitePar() {
        return traitePar;
    }

    public void setTraitePar(UserInfo traitePar) {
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

    public UUID getMutuelleCreeeId() {
        return mutuelleCreeeId;
    }

    public void setMutuelleCreeeId(UUID mutuelleCreeeId) {
        this.mutuelleCreeeId = mutuelleCreeeId;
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

    // ============ GETTERS & SETTERS SUPPLÉMENTAIRES ============

    public String getSiege() {
        return siege;
    }

    public void setSiege(String siege) {
        this.siege = siege;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRegionNom() {
        return regionNom;
    }

    public void setRegionNom(String regionNom) {
        this.regionNom = regionNom;
    }

    public String getFederationNom() {
        return federationNom;
    }

    public void setFederationNom(String federationNom) {
        this.federationNom = federationNom;
    }
}
