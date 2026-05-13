package com.example.gestionmutuelles.centre_sante.ActeMedical.Entity;

import com.example.gestionmutuelles.Entity.Adherent;
import com.example.gestionmutuelles.Entity.PersonneACharge;
import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Entity.Convention;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutActeMedical;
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
 * Entité représentant un acte médical (feuille de soins) pour un bénéficiaire
 * Regroupe tous les soins reçus lors d'une visite au centre de santé
 */
@Entity
@Table(name = "acte_medical")
public class ActeMedical {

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

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutActeMedical statut = StatutActeMedical.EN_ATTENTE;

    @OneToMany(mappedBy = "acteMedical", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneActeMedical> lignes = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructeurs
    public ActeMedical() {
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

    public StatutActeMedical getStatut() {
        return statut;
    }

    public void setStatut(StatutActeMedical statut) {
        this.statut = statut;
    }

    public List<LigneActeMedical> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneActeMedical> lignes) {
        this.lignes = lignes;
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

    // Méthode helper pour ajouter une ligne
    public void addLigne(LigneActeMedical ligne) {
        lignes.add(ligne);
        ligne.setActeMedical(this);
    }

    // Méthode helper pour supprimer une ligne
    public void removeLigne(LigneActeMedical ligne) {
        lignes.remove(ligne);
        ligne.setActeMedical(null);
    }
}
