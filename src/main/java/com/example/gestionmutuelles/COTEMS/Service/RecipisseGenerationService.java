package com.example.gestionmutuelles.COTEMS.Service;

import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Div;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.borders.SolidBorder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

/**
 * Service pour la génération de PDFs de récépissés de demandes d'agrément
 */
@Service
public class RecipisseGenerationService {

    @Value("${app.upload.directory:uploads}")
    private String uploadDirectory;

    /**
     * Générer et sauvegarder le PDF du récépissé
     * 
     * @param demandeId   ID de la demande (pour le répertoire)
     * @param codeReleve  Code de la demande (pour le numéro du récépissé)
     * @param type        Type de structure (MUTUELLE, FEDERATION, UNION)
     * @param nom         Nom de la structure
     * @param abreviation Abréviation/Sigle de la structure
     * @param adresse     Adresse du siège
     * @param telephone   Téléphone
     * @return Le chemin du fichier généré (relatif)
     */
    public String genererRecepisse(UUID demandeId, String codeReleve, String type, String nom, String abreviation,
            String adresse, String telephone) {
        try {
            // Créer le répertoire s'il n'existe pas
            Path recipisseDir = Paths.get(uploadDirectory, "recipisse", demandeId.toString());
            Files.createDirectories(recipisseDir);

            // Générer un UUID pour le nom du fichier
            String fileName = UUID.randomUUID() + ".pdf";
            Path filePath = recipisseDir.resolve(fileName);

            // Créer le document PDF
            PdfWriter writer = new PdfWriter(filePath.toFile());
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc, PageSize.A4);
            document.setMargins(20, 20, 20, 20);

            // Ajouter le contenu du récépissé
            addRecepissePdfContent(document, codeReleve, type, nom, abreviation, adresse, telephone);

            document.close();

            // Retourner le chemin relatif pour l'URL
            return "uploads/recipisse/" + demandeId + "/" + fileName;

        } catch (FileNotFoundException e) {
            System.err.println("❌ Erreur lors de la génération du PDF du récépissé: " + e.getMessage());
            throw new RuntimeException("Impossible de générer le récépissé PDF", e);
        } catch (Exception e) {
            System.err.println("❌ Erreur technique lors de la génération du PDF: " + e.getMessage());
            throw new RuntimeException("Erreur lors de la génération du récépissé", e);
        }
    }

    /**
     * Ajouter le contenu du récépissé dans le document PDF
     */
    private void addRecepissePdfContent(Document document, String codeReleve, String type, String nom,
            String abreviation,
            String adresse, String telephone) {

        // Titre avec numéro entouré d'une bordure noire
        Div titleBox = new Div()
                .setBorder(new SolidBorder(ColorConstants.BLACK, 2))
                .setPadding(15)
                .setMarginBottom(30);

        Paragraph titleText = new Paragraph("RECEPISSE DE DEPOT DE DEMANDE D'AGREMENT")
                .setFontSize(12)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(10);

        Paragraph numeroText = new Paragraph("N°" + codeReleve + "/COTEMS")
                .setFontSize(11)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER);

        titleBox.add(titleText);
        titleBox.add(numeroText);
        document.add(titleBox);

        // Déterminer le type de structure
        String typeStructure = "";
        switch (type.toUpperCase()) {
            case "MUTUELLE":
                typeStructure = "Mutuelle";
                break;
            case "FEDERATION":
                typeStructure = "Fédération";
                break;
            case "UNION":
                typeStructure = "Union";
                break;
            default:
                typeStructure = "Structure";
        }

        // Contenu principal du récépissé - Format standard exact
        String contenuRecepisse = String.format(
                "Il est délivré un récépissé de dépôt de demande d'agrément à la %s « %s » en abrégé « %s », dont le siège est situé à %s, Tél : %s, conformément aux dispositions de l'article 3 alinéa 4 de l'arrêté N°2023-038/MFPTPS/SG/DGPS/DPM du 30 mars 2023 portant fixation des conditions, modalités et procédures d'agrément et d'immatriculation des mutuelles sociales et de leurs structures faîtières.",
                typeStructure, nom, abreviation, adresse, telephone);

        Paragraph corps = new Paragraph(contenuRecepisse)
                .setFontSize(11)
                .setMarginBottom(30);
        document.add(corps);

        // Deuxième paragraphe
        Paragraph decision = new Paragraph(
                "Le Ministre chargé de la mutualité sociale prendra une décision à l'issue de l'instruction du dossier par le Comité technique de la mutualité sociale (COTEMS).")
                .setFontSize(11)
                .setMarginBottom(40);
        document.add(decision);

        // Signature
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("fr-FR"));
        String dateFormatted = today.format(formatter);

        Paragraph signature = new Paragraph("Ouagadougou, le " + dateFormatted)
                .setFontSize(11)
                .setTextAlignment(TextAlignment.RIGHT)
                .setMarginBottom(40);
        document.add(signature);

        Paragraph signataire = new Paragraph("Le Secrétaire Technique")
                .setFontSize(11)
                .setTextAlignment(TextAlignment.RIGHT);
        document.add(signataire);
    }

    /**
     * Vérifier si le fichier du récépissé existe
     */
    public boolean recipisseExiste(String cheminRelatif) {
        try {
            Path filePath = Paths.get(uploadDirectory, cheminRelatif.replace("uploads/", ""));
            return Files.exists(filePath);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Obtenir le chemin absolu du fichier
     * Convertit un chemin relatif (uploads/recipisse/...) en chemin absolu
     */
    public Path getCheminAbsolu(String cheminRelatif) {
        // Supprimer le préfixe "uploads/" s'il existe
        String cheminSansPrefix = cheminRelatif.startsWith("uploads/")
                ? cheminRelatif.substring("uploads/".length())
                : cheminRelatif;

        // Construire le chemin absolu en utilisant uploadDirectory
        return Paths.get(uploadDirectory, cheminSansPrefix);
    }
}
