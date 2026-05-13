package com.example.gestionmutuelles.Entity;

import com.example.gestionmutuelles.Enum.ModePaiement;
import com.example.gestionmutuelles.Enum.StatutAdhesion;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "adhesions", indexes = {
        @Index(name = "idx_adhesion_adherent", columnList = "adherent_id"),
        @Index(name = "idx_adhesion_mutuelle", columnList = "mutuelle_id"),
        @Index(name = "idx_adhesion_systeme", columnList = "systeme_adhesion_id")
})
public class Adhesion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "adherent_id", nullable = false)
    private Adherent adherent;

    @ManyToOne(optional = false)
    @JoinColumn(name = "mutuelle_id", nullable = false)
    private Mutuelle mutuelle;

    @ManyToOne(optional = false)
    @JoinColumn(name = "systeme_adhesion_id", nullable = false)
    private SystemeAdhesion systemeAdhesion;

    @Column(nullable = false)
    private Integer montant;

    @Enumerated(EnumType.STRING)
    private StatutAdhesion statut;

    @Column(nullable = false, unique = true)
    private String numeroAdhesion;

    private LocalDate datePaiement;

    @Enumerated(EnumType.STRING)
    private ModePaiement modePaiement;

    @Column(nullable = false)
    private LocalDateTime dateAdhesion;

    private boolean actif = true;

    /* getters & setters */

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public Adherent getAdherent() {
        return adherent;
    }

    public void setAdherent(Adherent adherent) {
        this.adherent = adherent;
    }

    public Mutuelle getMutuelle() {
        return mutuelle;
    }

    public void setMutuelle(Mutuelle mutuelle) {
        this.mutuelle = mutuelle;
    }

    public LocalDateTime getDateAdhesion() {
        return dateAdhesion;
    }

    public void setDateAdhesion(LocalDateTime dateAdhesion) {
        this.dateAdhesion = dateAdhesion;
    }

    public LocalDate getDatePaiement() {
        return datePaiement;
    }

    public void setDatePaiement(LocalDate datePaiement) {
        this.datePaiement = datePaiement;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public ModePaiement getModePaiement() {
        return modePaiement;
    }

    public void setModePaiement(ModePaiement modePaiement) {
        this.modePaiement = modePaiement;
    }

    public Integer getMontant() {
        return montant;
    }

    public void setMontant(Integer montant) {
        this.montant = montant;
    }

    public String getNumeroAdhesion() {
        return numeroAdhesion;
    }

    public void setNumeroAdhesion(String numeroAdhesion) {
        this.numeroAdhesion = numeroAdhesion;
    }

    public StatutAdhesion getStatut() {
        return statut;
    }

    public void setStatut(StatutAdhesion statut) {
        this.statut = statut;
    }

    public SystemeAdhesion getSystemeAdhesion() {
        return systemeAdhesion;
    }

    public void setSystemeAdhesion(SystemeAdhesion systemeAdhesion) {
        this.systemeAdhesion = systemeAdhesion;
    }
}