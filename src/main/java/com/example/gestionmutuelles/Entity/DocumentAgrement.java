package com.example.gestionmutuelles.Entity;

import com.example.gestionmutuelles.Enum.TypeDocumentAgrement;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Entité représentant un document joint à une demande d'agrément
 * Stocke les métadonnées et le chemin du fichier uploadé
 */
@Entity
@Table(name = "documents_agrement", indexes = {
        @Index(name = "idx_document_agrement_demande", columnList = "demande_agrement_id"),
        @Index(name = "idx_document_agrement_federation_demande", columnList = "federation_demande_agrement_id"),
        @Index(name = "idx_document_agrement_union_demande", columnList = "union_demande_agrement_id"),
        @Index(name = "idx_document_agrement_type", columnList = "type_document")
})
public class DocumentAgrement {

    @Id
    @GeneratedValue
    private UUID id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_agrement_id", nullable = true)
    private DemandeAgrement demandeAgrement;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "federation_demande_agrement_id")
    private FederationDemandeAgrement federationDemandeAgrement;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "union_demande_agrement_id")
    private UnionDemandeAgrement unionDemandeAgrement;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_document", nullable = false, length = 50)
    private TypeDocumentAgrement typeDocument;

    /**
     * Nom du fichier original uploadé
     */
    @Column(name = "nom_fichier", nullable = false, length = 255)
    private String nomFichier;

    /**
     * Chemin de stockage du fichier sur le serveur
     */
    @Column(name = "chemin_fichier", nullable = false, length = 500)
    private String cheminFichier;

    /**
     * Type MIME du fichier (application/pdf, image/jpeg, etc.)
     */
    @Column(name = "type_mime", length = 100)
    private String typeMime;

    /**
     * Taille du fichier en octets
     */
    @Column(name = "taille_fichier")
    private Long tailleFichier;

    /**
     * Indique si le document a été validé par l'admin
     */
    @Column(name = "est_valide", nullable = false)
    private Boolean estValide = false;

    /**
     * Commentaire de l'admin sur ce document
     */
    @Column(name = "commentaire_admin", columnDefinition = "TEXT")
    private String commentaireAdmin;

    @Column(name = "date_upload", nullable = false, updatable = false)
    private Instant dateUpload;

    @Column(name = "date_validation")
    private Instant dateValidation;

    @PrePersist
    void onCreate() {
        dateUpload = Instant.now();
        if (estValide == null) {
            estValide = false;
        }
    }

    // ============ GETTERS & SETTERS ============

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public DemandeAgrement getDemandeAgrement() {
        return demandeAgrement;
    }

    public void setDemandeAgrement(DemandeAgrement demandeAgrement) {
        this.demandeAgrement = demandeAgrement;
    }

    public TypeDocumentAgrement getTypeDocument() {
        return typeDocument;
    }

    public void setTypeDocument(TypeDocumentAgrement typeDocument) {
        this.typeDocument = typeDocument;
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

    public FederationDemandeAgrement getFederationDemandeAgrement() {
        return federationDemandeAgrement;
    }

    public void setFederationDemandeAgrement(FederationDemandeAgrement federationDemandeAgrement) {
        this.federationDemandeAgrement = federationDemandeAgrement;
    }

    public UnionDemandeAgrement getUnionDemandeAgrement() {
        return unionDemandeAgrement;
    }

    public void setUnionDemandeAgrement(UnionDemandeAgrement unionDemandeAgrement) {
        this.unionDemandeAgrement = unionDemandeAgrement;
    }
}
