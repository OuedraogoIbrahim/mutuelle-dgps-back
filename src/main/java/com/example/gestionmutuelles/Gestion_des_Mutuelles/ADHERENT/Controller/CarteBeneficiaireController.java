package com.example.gestionmutuelles.Gestion_des_Mutuelles.ADHERENT.Controller;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.ADHERENT.Service.CarteBeneficiaireService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controller pour la génération des cartes de bénéficiaires
 */
@RestController
@RequestMapping("/api/v1/carte-beneficiaire")
@PreAuthorize("hasRole('GESTIONNAIRE_MUTUELLE')")
public class CarteBeneficiaireController {

    private final CarteBeneficiaireService carteService;

    public CarteBeneficiaireController(CarteBeneficiaireService carteService) {
        this.carteService = carteService;
    }

    /**
     * Génère et télécharge la carte d'un adhérent
     * GET /api/v1/carte-beneficiaire/adherent/{adherentId}
     */
    @GetMapping("/adherent/{adherentId}")
    public ResponseEntity<byte[]> genererCarteAdherent(@PathVariable UUID adherentId) {
        try {
            byte[] pdfBytes = carteService.genererCarteAdherent(adherentId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "carte_adherent_" + adherentId + ".pdf");
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Génère et télécharge la carte d'une personne à charge
     * GET /api/v1/carte-beneficiaire/personne-a-charge/{personneId}
     */
    @GetMapping("/personne-a-charge/{personneId}")
    public ResponseEntity<byte[]> genererCartePersonneACharge(@PathVariable UUID personneId) {
        try {
            byte[] pdfBytes = carteService.genererCartePersonneACharge(personneId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "carte_personne_a_charge_" + personneId + ".pdf");
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
