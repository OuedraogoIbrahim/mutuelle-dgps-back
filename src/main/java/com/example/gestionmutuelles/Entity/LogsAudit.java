package com.example.gestionmutuelles.Entity;

import com.example.gestionmutuelles.Enum.StatutAudit;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "logs_audit", indexes = {
        @Index(name = "idx_audit_user", columnList = "user_id"),
        @Index(name = "idx_audit_action", columnList = "action"),
        @Index(name = "idx_audit_module", columnList = "module"),
        @Index(name = "idx_audit_timestamp", columnList = "timestamp"),
        @Index(name = "idx_audit_entite", columnList = "entite_type, entite_id")
})
public class LogsAudit {

    @Id
    @GeneratedValue // ✅ AJOUT: Génération automatique de l'ID
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, length = 100)
    private String action;

    @Column(nullable = false, length = 100)
    private String module;

    @Column(length = 100)
    private String entiteType;

    private UUID entiteId;

    // ✅ CORRECTION: jsonb changé en JSON (compatible MySQL)
    @Column(columnDefinition = "JSON")
    private String valeursAvant;

    // ✅ CORRECTION: jsonb changé en JSON (compatible MySQL)
    @Column(columnDefinition = "JSON")
    private String valeursApres;

    @Column(length = 50)
    private String ipAddress;

    private LocalDateTime timestamp = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutAudit statut;

    @Column(columnDefinition = "TEXT")
    private String messageErreur;

    // ✅ AJOUT: Constructeur par défaut (requis par JPA)
    public LogsAudit() {
    }

    // Getters et Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public String getEntiteType() {
        return entiteType;
    }

    public void setEntiteType(String entiteType) {
        this.entiteType = entiteType;
    }

    public UUID getEntiteId() {
        return entiteId;
    }

    public void setEntiteId(UUID entiteId) {
        this.entiteId = entiteId;
    }

    public String getValeursAvant() {
        return valeursAvant;
    }

    public void setValeursAvant(String valeursAvant) {
        this.valeursAvant = valeursAvant;
    }

    public String getValeursApres() {
        return valeursApres;
    }

    public void setValeursApres(String valeursApres) {
        this.valeursApres = valeursApres;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public StatutAudit getStatut() {
        return statut;
    }

    public void setStatut(StatutAudit statut) {
        this.statut = statut;
    }

    public String getMessageErreur() {
        return messageErreur;
    }

    public void setMessageErreur(String messageErreur) {
        this.messageErreur = messageErreur;
    }
}