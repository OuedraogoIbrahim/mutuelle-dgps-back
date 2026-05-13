package com.example.gestionmutuelles.Entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "cotisations")
public class Cotisation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "adherent_id")
    private Adherent adherent;

    @ManyToOne
    @JoinColumn(name = "personne_a_charge_id")
    private PersonneACharge personneACharge;

    @Column(name = "systeme_adhesion_id", nullable = false)
    private UUID systemeAdhesionId;

    @Column(name = "systeme_adhesion_nom", nullable = false, length = 100)
    private String systemeAdhesionNom;

    @Column(nullable = false)
    private Integer annee;

    @Column(name = "montant_cotisation", nullable = false, precision = 10, scale = 2)
    private BigDecimal montantCotisation;

    @Column(name = "montant_paye", precision = 10, scale = 2)
    private BigDecimal montantPaye;

    @Column(name = "date_paiement")
    private LocalDateTime datePaiement;

    @Column(name = "date_debut_soins")
    private LocalDateTime dateDebutSoins;

    @Column(name = "parrain_id")
    private UUID parrainId; // ID du parrain qui a payé la cotisation (nullable)

    @Column(length = 50)
    private String statut; // EN_ATTENTE, PAYEE, EN_RETARD, ANNULEE, EXONEREE

    @Column(name = "methode_paiement", length = 50)
    private String methodePaiement; // ESPECES, MOBILE_MONEY, VIREMENT, CHEQUE

    @Column(name = "reference_paiement", length = 100)
    private String referencePaiement;

    @Column(name = "est_standard", nullable = false)
    private Boolean estStandard = true; // Par défaut true

    @Column(name = "pack_id")
    private UUID packId; // Nullable - correspond au pack associé si estStandard est false

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();

        // Validation : exactement un des deux (adherent ou personneACharge) doit être
        // défini
        if ((adherent == null && personneACharge == null) || (adherent != null && personneACharge != null)) {
            throw new IllegalStateException(
                    "Une cotisation doit être liée soit à un adhérent, soit à une personne à charge (mais pas les deux)");
        }

        if (statut == null) {
            statut = "EN_ATTENTE";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Adherent getAdherent() {
        return adherent;
    }

    public void setAdherent(Adherent adherent) {
        this.adherent = adherent;
    }

    public PersonneACharge getPersonneACharge() {
        return personneACharge;
    }

    public void setPersonneACharge(PersonneACharge personneACharge) {
        this.personneACharge = personneACharge;
    }

    public UUID getSystemeAdhesionId() {
        return systemeAdhesionId;
    }

    public void setSystemeAdhesionId(UUID systemeAdhesionId) {
        this.systemeAdhesionId = systemeAdhesionId;
    }

    public String getSystemeAdhesionNom() {
        return systemeAdhesionNom;
    }

    public void setSystemeAdhesionNom(String systemeAdhesionNom) {
        this.systemeAdhesionNom = systemeAdhesionNom;
    }

    public Integer getAnnee() {
        return annee;
    }

    public void setAnnee(Integer annee) {
        this.annee = annee;
    }

    public BigDecimal getMontantCotisation() {
        return montantCotisation;
    }

    public void setMontantCotisation(BigDecimal montantCotisation) {
        this.montantCotisation = montantCotisation;
    }

    public BigDecimal getMontantPaye() {
        return montantPaye;
    }

    public void setMontantPaye(BigDecimal montantPaye) {
        this.montantPaye = montantPaye;
    }

    public LocalDateTime getDatePaiement() {
        return datePaiement;
    }

    public void setDatePaiement(LocalDateTime datePaiement) {
        this.datePaiement = datePaiement;
    }

    public LocalDateTime getDateDebutSoins() {
        return dateDebutSoins;
    }

    public void setDateDebutSoins(LocalDateTime dateDebutSoins) {
        this.dateDebutSoins = dateDebutSoins;
    }

    public UUID getParrainId() {
        return parrainId;
    }

    public void setParrainId(UUID parrainId) {
        this.parrainId = parrainId;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getMethodePaiement() {
        return methodePaiement;
    }

    public void setMethodePaiement(String methodePaiement) {
        this.methodePaiement = methodePaiement;
    }

    public String getReferencePaiement() {
        return referencePaiement;
    }

    public void setReferencePaiement(String referencePaiement) {
        this.referencePaiement = referencePaiement;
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

    public Boolean getEstStandard() {
        return estStandard;
    }

    public void setEstStandard(Boolean estStandard) {
        this.estStandard = estStandard;
    }

    public UUID getPackId() {
        return packId;
    }

    public void setPackId(UUID packId) {
        this.packId = packId;
    }
}
