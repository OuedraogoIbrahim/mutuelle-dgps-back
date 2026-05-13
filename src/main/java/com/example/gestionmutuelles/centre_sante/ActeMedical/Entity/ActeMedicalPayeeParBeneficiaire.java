package com.example.gestionmutuelles.centre_sante.ActeMedical.Entity;

import com.example.gestionmutuelles.Entity.Adherent;
import com.example.gestionmutuelles.Entity.PersonneACharge;
import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Entity.Convention;
import com.example.gestionmutuelles.Entity.Mutuelle;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entité représentant un acte médical payé en totalité par le bénéficiaire
 * Ces actes ne sont pas remboursés par la mutuelle
 */
@Entity
@Table(name = "actes_medicaux_payees_par_beneficiaire")
public class ActeMedicalPayeeParBeneficiaire {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "date_acte", nullable = false)
    private LocalDate dateActe;

    // Le bénéficiaire peut être soit un adhérent, soit une personne à charge
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "adherent_id")
    private Adherent adherent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "personne_a_charge_id")
    private PersonneACharge personneACharge;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "centre_sante_id", nullable = false)
    private CentreSante centreSante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "convention_id", nullable = false)
    private Convention convention;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mutuelle_id", nullable = false)
    private Mutuelle mutuelle;

    @Column(name = "montant_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal montantTotal = BigDecimal.ZERO;

    @Column(name = "part_beneficiaire", nullable = false, precision = 10, scale = 2)
    private BigDecimal partBeneficiaire = BigDecimal.ZERO;

    @Column(name = "part_mutuelle", nullable = false, precision = 10, scale = 2)
    private BigDecimal partMutuelle = BigDecimal.ZERO;

    @Column(name = "est_rembourse_mutuelle", nullable = false)
    private Boolean estRembourceMutuelle = false;

    @OneToMany(mappedBy = "acteMedicalPayeeParBeneficiaire", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneActeMedicalPayeeParBeneficiaire> lignes = new ArrayList<>();

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructeurs
    public ActeMedicalPayeeParBeneficiaire() {
    }

    // Getters et Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public LocalDate getDateActe() {
        return dateActe;
    }

    public void setDateActe(LocalDate dateActe) {
        this.dateActe = dateActe;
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

    /**
     * Méthode helper pour obtenir le bénéficiaire (adhérent ou personne à charge)
     */
    public Object getBeneficiaire() {
        return adherent != null ? adherent : personneACharge;
    }

    /**
     * Méthode helper pour définir le bénéficiaire
     */
    public void setBeneficiaire(Object beneficiaire) {
        if (beneficiaire instanceof Adherent) {
            this.adherent = (Adherent) beneficiaire;
            this.personneACharge = null;
        } else if (beneficiaire instanceof PersonneACharge) {
            this.personneACharge = (PersonneACharge) beneficiaire;
            this.adherent = null;
        } else {
            throw new IllegalArgumentException("Le bénéficiaire doit être soit un Adherent, soit une PersonneACharge");
        }
    }

    public CentreSante getCentreSante() {
        return centreSante;
    }

    public void setCentreSante(CentreSante centreSante) {
        this.centreSante = centreSante;
    }

    public Convention getConvention() {
        return convention;
    }

    public void setConvention(Convention convention) {
        this.convention = convention;
    }

    public Mutuelle getMutuelle() {
        return mutuelle;
    }

    public void setMutuelle(Mutuelle mutuelle) {
        this.mutuelle = mutuelle;
    }

    public BigDecimal getMontantTotal() {
        return montantTotal;
    }

    public void setMontantTotal(BigDecimal montantTotal) {
        this.montantTotal = montantTotal;
    }

    public BigDecimal getPartBeneficiaire() {
        return partBeneficiaire;
    }

    public void setPartBeneficiaire(BigDecimal partBeneficiaire) {
        this.partBeneficiaire = partBeneficiaire;
    }

    public BigDecimal getPartMutuelle() {
        return partMutuelle;
    }

    public void setPartMutuelle(BigDecimal partMutuelle) {
        this.partMutuelle = partMutuelle;
    }

    public Boolean getEstRembourceMutuelle() {
        return estRembourceMutuelle;
    }

    public void setEstRembourceMutuelle(Boolean estRembourceMutuelle) {
        this.estRembourceMutuelle = estRembourceMutuelle;
    }

    public List<LigneActeMedicalPayeeParBeneficiaire> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneActeMedicalPayeeParBeneficiaire> lignes) {
        this.lignes = lignes;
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
}
