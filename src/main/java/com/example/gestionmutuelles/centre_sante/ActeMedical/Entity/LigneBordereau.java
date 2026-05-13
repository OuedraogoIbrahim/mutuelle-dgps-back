package com.example.gestionmutuelles.centre_sante.ActeMedical.Entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Ligne de bordereau : détail par bénéficiaire
 */
@Entity
@Table(name = "ligne_bordereau")
public class LigneBordereau {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bordereau_id", nullable = false)
    private Bordereau bordereau;

    @Column(name = "beneficiaire_id", nullable = false)
    private UUID beneficiaireId;

    @Column(name = "beneficiaire_nom", nullable = false, length = 100)
    private String beneficiaireNom;

    @Column(name = "beneficiaire_prenom", nullable = false, length = 100)
    private String beneficiairePrenom;

    @Column(name = "numero_carte", length = 50)
    private String numeroCarte;

    @Column(name = "nombre_actes", nullable = false)
    private Integer nombreActes;

    @Column(name = "montant_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantTotal;

    // Constructeurs
    public LigneBordereau() {
    }

    // Getters et Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Bordereau getBordereau() {
        return bordereau;
    }

    public void setBordereau(Bordereau bordereau) {
        this.bordereau = bordereau;
    }

    public UUID getBeneficiaireId() {
        return beneficiaireId;
    }

    public void setBeneficiaireId(UUID beneficiaireId) {
        this.beneficiaireId = beneficiaireId;
    }

    public String getBeneficiaireNom() {
        return beneficiaireNom;
    }

    public void setBeneficiaireNom(String beneficiaireNom) {
        this.beneficiaireNom = beneficiaireNom;
    }

    public String getBeneficiairePrenom() {
        return beneficiairePrenom;
    }

    public void setBeneficiairePrenom(String beneficiairePrenom) {
        this.beneficiairePrenom = beneficiairePrenom;
    }

    public String getNumeroCarte() {
        return numeroCarte;
    }

    public void setNumeroCarte(String numeroCarte) {
        this.numeroCarte = numeroCarte;
    }

    public Integer getNombreActes() {
        return nombreActes;
    }

    public void setNombreActes(Integer nombreActes) {
        this.nombreActes = nombreActes;
    }

    public BigDecimal getMontantTotal() {
        return montantTotal;
    }

    public void setMontantTotal(BigDecimal montantTotal) {
        this.montantTotal = montantTotal;
    }
}
