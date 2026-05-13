package com.example.gestionmutuelles.ORGANISATIONS.DTO;

import com.example.gestionmutuelles.Entity.Pack;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class MutuelleDetailDTO {
    private UUID id;
    private String code;
    private String nom;
    private String abbreviation;
    private String mail;
    private String adresse;
    private String telephone;
    private String siteWeb;
    private String type;
    private String categorie;
    private BigDecimal montantCotisation;
    private Integer dureeObservationMois;
    private String statut;
    private Boolean estAgreee;
    private String regionNom;
    private String provinceName;
    private String communeName;

    // Statistiques
    private Long totalAdherents;
    private Long totalPersonnesACharge;
    private Long totalBeneficiaires;
    private Long totalBeneficiairesAJour;
    private Long totalPacks;
    private Long totalCentresSante;
    private List<Pack> packs;

    public MutuelleDetailDTO() {
    }

    // Getters et Setters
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

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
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

    public String getSiteWeb() {
        return siteWeb;
    }

    public void setSiteWeb(String siteWeb) {
        this.siteWeb = siteWeb;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public BigDecimal getMontantCotisation() {
        return montantCotisation;
    }

    public void setMontantCotisation(BigDecimal montantCotisation) {
        this.montantCotisation = montantCotisation;
    }

    public Integer getDureeObservationMois() {
        return dureeObservationMois;
    }

    public void setDureeObservationMois(Integer dureeObservationMois) {
        this.dureeObservationMois = dureeObservationMois;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public Boolean getEstAgreee() {
        return estAgreee;
    }

    public void setEstAgreee(Boolean estAgreee) {
        this.estAgreee = estAgreee;
    }

    public String getRegionNom() {
        return regionNom;
    }

    public void setRegionNom(String regionNom) {
        this.regionNom = regionNom;
    }

    public String getProvinceName() {
        return provinceName;
    }

    public void setProvinceName(String provinceName) {
        this.provinceName = provinceName;
    }

    public String getCommuneName() {
        return communeName;
    }

    public void setCommuneName(String communeName) {
        this.communeName = communeName;
    }

    public Long getTotalAdherents() {
        return totalAdherents;
    }

    public void setTotalAdherents(Long totalAdherents) {
        this.totalAdherents = totalAdherents;
    }

    public Long getTotalPersonnesACharge() {
        return totalPersonnesACharge;
    }

    public void setTotalPersonnesACharge(Long totalPersonnesACharge) {
        this.totalPersonnesACharge = totalPersonnesACharge;
    }

    public Long getTotalBeneficiaires() {
        return totalBeneficiaires;
    }

    public void setTotalBeneficiaires(Long totalBeneficiaires) {
        this.totalBeneficiaires = totalBeneficiaires;
    }

    public Long getTotalBeneficiairesAJour() {
        return totalBeneficiairesAJour;
    }

    public void setTotalBeneficiairesAJour(Long totalBeneficiairesAJour) {
        this.totalBeneficiairesAJour = totalBeneficiairesAJour;
    }

    public Long getTotalPacks() {
        return totalPacks;
    }

    public void setTotalPacks(Long totalPacks) {
        this.totalPacks = totalPacks;
    }

    public Long getTotalCentresSante() {
        return totalCentresSante;
    }

    public void setTotalCentresSante(Long totalCentresSante) {
        this.totalCentresSante = totalCentresSante;
    }

    public List<Pack> getPacks() {
        return packs;
    }

    public void setPacks(List<Pack> packs) {
        this.packs = packs;
    }
}
