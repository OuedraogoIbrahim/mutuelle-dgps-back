package com.example.gestionmutuelles.ORGANISATIONS.Actualite.dto;

import com.example.gestionmutuelles.Enum.StatutActualite;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganisationsActualiteUpdateDTO {
    @Size(min = 3, max = 200, message = "Le titre doit contenir entre 3 et 200 caractères")
    private String titre;

    @Size(min = 10, max = 5000, message = "La description doit contenir entre 10 et 5000 caractères")
    private String description;

    private StatutActualite statut;

    // Note: L'image est gérée via multipart form data (pas dans ce DTO)
}
