package com.example.gestionmutuelles.ORGANISATIONS.Actualite.dto;

import com.example.gestionmutuelles.Enum.StatutActualite;
import com.example.gestionmutuelles.Enum.TypeSoumettant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganisationsActualiteDTO {
    private UUID id;
    private String titre;
    private String description;
    private String image;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDate dateValidite;
    private StatutActualite statut;
    private String motifRejet;
    private TypeSoumettant typeSoumettant;
    private UUID soumettantId;
    private String soumettantNom;
}
