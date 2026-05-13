package com.example.gestionmutuelles.centre_sante.ActeMedical.Entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entité représentant une ligne d'acte médical payée par le bénéficiaire
 * Détaille chaque service/soin fourni lors de la visite
 */
@Entity
@Table(name = "lignes_actes_medicaux_payees_par_beneficiaire")
public class LigneActeMedicalPayeeParBeneficiaire {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "acte_medical_payee_par_beneficiaire_id", nullable = false)
    private ActeMedicalPayeeParBeneficiaire acteMedicalPayeeParBeneficiaire;

    @Column(name = "type_soins", nullable = false, length = 100)
    private String typeSoins;

    @Column(name = "service_soins", nullable = false, length = 255)
    private String serviceSoins;

    @Column(name = "montant", nullable = false, precision = 10, scale = 2)
    private BigDecimal montant;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Constructeurs
    public LigneActeMedicalPayeeParBeneficiaire() {
    }

    public LigneActeMedicalPayeeParBeneficiaire(String typeSoins, String serviceSoins, BigDecimal montant) {
        this.typeSoins = typeSoins;
        this.serviceSoins = serviceSoins;
        this.montant = montant;
    }

    // Getters et Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public ActeMedicalPayeeParBeneficiaire getActeMedicalPayeeParBeneficiaire() {
        return acteMedicalPayeeParBeneficiaire;
    }

    public void setActeMedicalPayeeParBeneficiaire(ActeMedicalPayeeParBeneficiaire acteMedicalPayeeParBeneficiaire) {
        this.acteMedicalPayeeParBeneficiaire = acteMedicalPayeeParBeneficiaire;
    }

    public String getTypeSoins() {
        return typeSoins;
    }

    public void setTypeSoins(String typeSoins) {
        this.typeSoins = typeSoins;
    }

    public String getServiceSoins() {
        return serviceSoins;
    }

    public void setServiceSoins(String serviceSoins) {
        this.serviceSoins = serviceSoins;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
