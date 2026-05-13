package com.example.gestionmutuelles.Entity;

import com.example.gestionmutuelles.Enum.TypeSoumettant;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entité pour les membres du conseil d'administration
 * (Mutuelle, Fédération, Union)
 */
@Entity
@Table(name = "membres_bureau")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MembreBureau {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false)
    private String telephone;

    @Column(nullable = false)
    private String fonction;

    @Column(name = "cassier_judiciaire_url")
    private String cassierJudiaireUrl;

    @Builder.Default
    @Column(nullable = false)
    private Boolean appartientConseilAdministration = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeSoumettant type;

    @Column(nullable = false, name = "demande_agrement_id")
    private UUID demandeAgrementId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
