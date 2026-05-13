package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO;

import com.example.gestionmutuelles.Enum.TypeDocumentAgrement;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO pour la réponse d'un document d'agrément
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentAgrementResponse {

    private UUID id;
    private TypeDocumentAgrement typeDocument;
    private String nomFichier;
    private String typeMime;
    private Long tailleFichier;
    private Boolean estValide;
    private String commentaireAdmin;
    private Instant dateUpload;
    private Instant dateValidation;
}
