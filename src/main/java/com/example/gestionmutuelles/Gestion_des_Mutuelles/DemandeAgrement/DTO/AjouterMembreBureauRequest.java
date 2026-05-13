package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour ajouter un seul membre du bureau d'une demande d'agrément
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AjouterMembreBureauRequest {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    @NotBlank(message = "Le téléphone est obligatoire")
    private String telephone;

    @NotBlank(message = "La fonction est obligatoire")
    private String fonction;
}
