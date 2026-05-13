package com.example.gestionmutuelles.Gestion_des_Mutuelles.ADHERENT.Service;

import com.example.gestionmutuelles.Entity.Adherent;
import com.example.gestionmutuelles.Entity.Cotisation;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Entity.PersonneACharge;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.ADHERENT.DTO.CarteBeneficiaireResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.Repository.CotisationRepository;
import com.example.gestionmutuelles.Mutuelle.Adherent.Repository.AdherentRepository;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.Repository.PersonneAChargeRepository;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.layout.borders.DottedBorder;
import com.itextpdf.layout.properties.VerticalAlignment;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Text;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import java.net.URL;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class CarteBeneficiaireService {

        private final AdherentRepository adherentRepository;
        private final PersonneAChargeRepository personneAChargeRepository;
        private final CotisationRepository cotisationRepository;

        private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        public CarteBeneficiaireService(
                        AdherentRepository adherentRepository,
                        PersonneAChargeRepository personneAChargeRepository,
                        CotisationRepository cotisationRepository) {
                this.adherentRepository = adherentRepository;
                this.personneAChargeRepository = personneAChargeRepository;
                this.cotisationRepository = cotisationRepository;
        }

        /**
         * Récupère la mutuelle de l'utilisateur connecté
         */
        private Mutuelle getCurrentMutuelle() {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                if (authentication != null && authentication.getPrincipal() instanceof User) {
                        User user = (User) authentication.getPrincipal();
                        if (user.getMutuelle() == null) {
                                throw new IllegalStateException("L'utilisateur n'est pas associé à une mutuelle");
                        }
                        return user.getMutuelle();
                }
                throw new EntityNotFoundException("Utilisateur non trouvé dans le contexte d'authentification");
        }

        /**
         * Génère la carte PDF pour un adhérent
         */
        @Transactional(readOnly = true)
        public byte[] genererCarteAdherent(UUID adherentId) throws Exception {
                Adherent adherent = adherentRepository.findById(adherentId)
                                .orElseThrow(() -> new IllegalArgumentException("Adhérent non trouvé"));

                CarteBeneficiaireResponse data = construireDataAdherent(adherent);
                return genererPdf(data);
        }

        /**
         * Génère la carte PDF pour une personne à charge
         */
        @Transactional(readOnly = true)
        public byte[] genererCartePersonneACharge(UUID personneId) throws Exception {
                PersonneACharge personne = personneAChargeRepository.findById(personneId)
                                .orElseThrow(() -> new IllegalArgumentException("Personne à charge non trouvée"));

                CarteBeneficiaireResponse data = construireDataPersonneACharge(personne);
                return genererPdf(data);
        }

        /**
         * Construit les données de la carte pour un adhérent
         */
        private CarteBeneficiaireResponse construireDataAdherent(Adherent adherent) {
                CarteBeneficiaireResponse data = new CarteBeneficiaireResponse();

                // Récupérer la mutuelle de l'utilisateur connecté
                Mutuelle mutuelle = getCurrentMutuelle();

                // Informations mutuelle
                data.setNomMutuelle(mutuelle.getNom());
                data.setTelephoneMutuelle(mutuelle.getTelephone());
                data.setAdresseMutuelle(mutuelle.getAdresse());
                data.setAnneeCouverture(LocalDate.now().getYear() + "-" + (LocalDate.now().getYear() + 1));

                // Informations bénéficiaire
                data.setNumeroCarte(adherent.getId().toString());
                data.setCodeBeneficiaire(adherent.getMatricule()); // Matricule pour adhérent
                data.setNom(adherent.getNom());
                data.setPrenoms(adherent.getPrenom());
                data.setDateNaissance(adherent.getDateNaissance());
                data.setLieuNaissance(adherent.getLieuNaissance());
                data.setSexe(adherent.getSexe());
                data.setDateAdhesion(adherent.getDateAdhesion());
                data.setLocalite(adherent.getLocalite() != null ? adherent.getLocalite().getNom() : "");
                data.setTelephone(adherent.getTelephone());
                data.setPhotoUrl(adherent.getPhotoUrl());
                data.setStatut(adherent.getStatut());
                data.setTypeBeneficiaire("ADHERENT");

                // Récupérer la dernière cotisation pour les dates de soins
                Optional<Cotisation> derniereCotisation = getDerniereCotisation(adherent.getId(), null);
                if (derniereCotisation.isPresent() && derniereCotisation.get().getDateDebutSoins() != null) {
                        LocalDate dateDebut = derniereCotisation.get().getDateDebutSoins().toLocalDate();
                        data.setDateDebutSoins(dateDebut);
                        data.setDateExpiration(LocalDate.now().plusYears(3)); // Expire après 3 ans à partir
                                                                              // d'aujourd'hui
                }

                return data;
        }

        /**
         * Construit les données de la carte pour une personne à charge
         */
        private CarteBeneficiaireResponse construireDataPersonneACharge(PersonneACharge personne) {
                CarteBeneficiaireResponse data = new CarteBeneficiaireResponse();

                // Récupérer la mutuelle de l'utilisateur connecté
                Mutuelle mutuelle = getCurrentMutuelle();

                // Informations mutuelle
                data.setNomMutuelle(mutuelle.getNom());
                data.setTelephoneMutuelle(mutuelle.getTelephone());
                data.setAdresseMutuelle(mutuelle.getAdresse());
                data.setAnneeCouverture(LocalDate.now().getYear() + "-" + (LocalDate.now().getYear() + 1));

                // Informations bénéficiaire
                data.setNumeroCarte(personne.getId().toString());
                data.setCodeBeneficiaire("PAC-" + personne.getId().toString().substring(0, 8).toUpperCase()); // Générer
                                                                                                              // un code
                data.setNom(personne.getNom());
                data.setPrenoms(personne.getPrenom());
                data.setDateNaissance(personne.getDateNaissance());
                data.setLieuNaissance(personne.getLieuNaissance());
                data.setSexe(personne.getSexe());
                data.setDateAdhesion(personne.getDateAdhesion());
                data.setLocalite(personne.getVillageLocalite() != null ? personne.getVillageLocalite().getNom() : "");
                data.setTelephone(personne.getTelephone());
                data.setPhotoUrl(personne.getPhotoUrl());
                data.setStatut(personne.getStatut());
                data.setTypeBeneficiaire("PERSONNE_A_CHARGE");

                // Récupérer la dernière cotisation pour les dates de soins
                Optional<Cotisation> derniereCotisation = getDerniereCotisation(null, personne.getId());
                if (derniereCotisation.isPresent() && derniereCotisation.get().getDateDebutSoins() != null) {
                        LocalDate dateDebut = derniereCotisation.get().getDateDebutSoins().toLocalDate();
                        data.setDateDebutSoins(dateDebut);
                        data.setDateExpiration(LocalDate.now().plusYears(3)); // Expire après 3 ans à partir
                                                                              // d'aujourd'hui
                }

                return data;
        }

        /**
         * Récupère la dernière cotisation payée pour un adhérent ou une personne à
         * charge
         */
        private Optional<Cotisation> getDerniereCotisation(UUID adherentId, UUID personneAChargeId) {
                List<Cotisation> cotisations;

                if (adherentId != null) {
                        cotisations = cotisationRepository.findByAdherentIdAndStatut(adherentId, "PAYEE");
                } else if (personneAChargeId != null) {
                        cotisations = cotisationRepository.findByPersonneAChargeIdAndStatut(personneAChargeId, "PAYEE");
                } else {
                        return Optional.empty();
                }

                return cotisations.stream()
                                .filter(c -> c.getDateDebutSoins() != null)
                                .max(Comparator.comparing(Cotisation::getDateDebutSoins));
        }

        /**
         * Génère le PDF de la carte à partir des données
         */
        private byte[] genererPdf(CarteBeneficiaireResponse data) throws Exception {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                PdfWriter writer = new PdfWriter(baos);
                PdfDocument pdf = new PdfDocument(writer);

                // Format carte bancaire : 85.60 mm × 53.98 mm = 242.6 × 152.9 points
                PageSize carteSize = new PageSize(242.6f, 152.9f);
                pdf.setDefaultPageSize(carteSize);

                Document document = new Document(pdf);
                document.setMargins(8, 8, 8, 8);

                DeviceRgb vertFluo = new DeviceRgb(0, 255, 0);
                DeviceRgb bordureDark = new DeviceRgb(40, 40, 40);
                DeviceRgb grisClair = new DeviceRgb(230, 230, 230);

                // ============================================================
                // /// PAGE 1 (RECTO) ///
                // ============================================================
                PdfCanvas canvas1 = new PdfCanvas(pdf.addNewPage());
                canvas1.roundRectangle(2, 2, carteSize.getWidth() - 4, carteSize.getHeight() - 4, 8);
                canvas1.setStrokeColor(bordureDark);
                canvas1.setLineWidth(1f);
                canvas1.stroke();

                // HEADER
                Table topTable = new Table(UnitValue.createPercentArray(new float[] { 15f, 70f, 15f }));
                topTable.setWidth(UnitValue.createPercentValue(100));

                Cell logoCell = new Cell().setBorder(Border.NO_BORDER).setVerticalAlignment(VerticalAlignment.MIDDLE)
                                .setTextAlignment(TextAlignment.LEFT).setPadding(0);
                Table logoPlaceholder = new Table(1).setWidth(25).setHeight(25)
                                .setHorizontalAlignment(HorizontalAlignment.LEFT);
                logoPlaceholder.addCell(new Cell().setBorder(new SolidBorder(new DeviceRgb(46, 139, 87), 1f))
                                .add(new Paragraph("LOGO").setFontSize(5).setTextAlignment(TextAlignment.CENTER))
                                .setVerticalAlignment(VerticalAlignment.MIDDLE));
                logoCell.add(logoPlaceholder);
                topTable.addCell(logoCell);

                Cell titleCell = new Cell().setBorder(Border.NO_BORDER).setTextAlignment(TextAlignment.CENTER)
                                .setVerticalAlignment(VerticalAlignment.BOTTOM).setPadding(0);
                titleCell.add(new Paragraph("CARTE DE MEMBRE").setFontSize(7f).setBold().setMargin(0)
                                .setMarginBottom(1f));
                titleCell.add(new Paragraph("MUTUELLE SOCIALE").setFontSize(7f).setBold().setMargin(0));
                topTable.addCell(titleCell);

                Cell photoCell = new Cell().setBorder(Border.NO_BORDER).setTextAlignment(TextAlignment.RIGHT)
                                .setVerticalAlignment(VerticalAlignment.TOP).setPadding(0);
                if (data.getPhotoUrl() != null && !data.getPhotoUrl().isEmpty()) {
                        try {
                                Image photo = new Image(
                                                com.itextpdf.io.image.ImageDataFactory.create(data.getPhotoUrl()));
                                photo.setWidth(28);
                                photo.setHeight(35);
                                photo.setBorder(new SolidBorder(bordureDark, 0.5f));
                                photo.setHorizontalAlignment(HorizontalAlignment.RIGHT);
                                photoCell.add(photo);
                        } catch (Exception e) {
                                Table pPlace = new Table(1).setWidth(28).setHeight(35)
                                                .setHorizontalAlignment(HorizontalAlignment.RIGHT);
                                pPlace.addCell(new Cell().setBorder(new SolidBorder(bordureDark, 0.5f))
                                                .add(new Paragraph("Photo").setFontSize(5)
                                                                .setTextAlignment(TextAlignment.CENTER)));
                                photoCell.add(pPlace);
                        }
                } else {
                        Table pPlace = new Table(1).setWidth(28).setHeight(35)
                                        .setHorizontalAlignment(HorizontalAlignment.RIGHT);
                        pPlace.addCell(new Cell().setBorder(new SolidBorder(bordureDark, 0.5f)).add(
                                        new Paragraph("Photo").setFontSize(5).setTextAlignment(TextAlignment.CENTER)));
                        photoCell.add(pPlace);
                }
                topTable.addCell(photoCell);

                document.add(topTable);

                Paragraph nomMutuelle = new Paragraph(
                                data.getNomMutuelle() != null ? data.getNomMutuelle().toUpperCase() : "")
                                .setFontSize(6.5f).setItalic().setBold().setMargin(0).setMarginTop(2f)
                                .setMarginBottom(2f);
                document.add(nomMutuelle);

                document.add(buildSimpleParagraph("Téléphone de la mutuelle :   ", data.getTelephoneMutuelle()));

                Table greenLine = new Table(1).setWidth(UnitValue.createPercentValue(100));
                greenLine.addCell(
                                new Cell().setBorder(Border.NO_BORDER).setBorderBottom(new SolidBorder(vertFluo, 1.5f))
                                                .setHeight(1.5f).setPadding(0).setMarginTop(1.5f).setMarginBottom(3f));
                document.add(greenLine);

                String neLe = data.getDateNaissance() != null ? data.getDateNaissance().format(DATE_FORMATTER) : "";
                String dateAdhesion = data.getDateAdhesion() != null ? data.getDateAdhesion().format(DATE_FORMATTER)
                                : "";
                String lieuNaissance = data.getLieuNaissance() != null ? data.getLieuNaissance() : "";
                String leSexe = data.getSexe() != null ? data.getSexe() : "";

                document.add(buildSimpleParagraph("Code bénéficiaire :   ", data.getCodeBeneficiaire()));
                document.add(buildSimpleParagraph("Nom :   ", data.getNom()));
                document.add(buildSimpleParagraph("Prénom(s) :   ", data.getPrenoms()));

                Paragraph neP = new Paragraph().setFontSize(6.5f).setMargin(0).setMarginBottom(2f);
                neP.add("Né le : ");
                neP.add(new Text(" " + neLe + " ").setBold());
                neP.add(" à ");
                neP.add(new Text(" " + lieuNaissance + " ").setBold());
                neP.add(" Sexe : ");
                neP.add(new Text(" " + leSexe).setBold());
                document.add(neP);

                Paragraph adH = new Paragraph().setFontSize(6.5f).setMargin(0).setMarginBottom(2f);
                adH.add("Date d'adhésion : ");
                adH.add(new Text(" " + dateAdhesion + " ").setBold());
                adH.add(" Localité : ");
                adH.add(new Text(" " + (data.getLocalite() != null ? data.getLocalite() : "") + " ").setBold());
                adH.add(" Tél : ");
                adH.add(new Text(" " + (data.getTelephone() != null ? data.getTelephone() : "")).setBold());
                document.add(adH);

                // ============================================================
                // /// PAGE 2 (VERSO) - DESIGN MOCKUP ///
                // ============================================================
                pdf.addNewPage();
                PdfCanvas canvas2 = new PdfCanvas(pdf.getPage(2));
                canvas2.roundRectangle(2, 2, carteSize.getWidth() - 4, carteSize.getHeight() - 4, 8);
                canvas2.setStrokeColor(bordureDark);
                canvas2.setLineWidth(1f);
                canvas2.stroke();

                // Nouveau design Verso : Haut avec Année (Gris) et Dates (Encadrées)
                Table versoHeader = new Table(UnitValue.createPercentArray(new float[] { 25f, 75f }));
                versoHeader.setWidth(UnitValue.createPercentValue(100));
                versoHeader.setMarginTop(10);

                // Colonne Gauche : Année (Fond Gris)
                Cell yearCell = new Cell().setBackgroundColor(grisClair).setVerticalAlignment(VerticalAlignment.MIDDLE)
                                .setTextAlignment(TextAlignment.CENTER).setBorder(Border.NO_BORDER).setPadding(5);
                yearCell.add(new Paragraph(data.getAnneeCouverture() != null ? data.getAnneeCouverture() : "2023-2024")
                                .setFontSize(10f).setBold().setFontColor(new DeviceRgb(50, 50, 50)));
                versoHeader.addCell(yearCell);

                // Colonne Droite : Dates de soins (Encadrées)
                String dateDebut = data.getDateDebutSoins() != null ? data.getDateDebutSoins().format(DATE_FORMATTER)
                                : "N/A";
                String dateExp = data.getDateExpiration() != null ? data.getDateExpiration().format(DATE_FORMATTER)
                                : "N/A";

                Table dateBox = new Table(1).setWidth(UnitValue.createPercentValue(100));
                dateBox.setBorder(new SolidBorder(bordureDark, 1f));

                Cell dateContent = new Cell().setBorder(Border.NO_BORDER).setPadding(4);

                Paragraph d1 = new Paragraph().setFontSize(6.5f).setMargin(0).setMarginBottom(4);
                d1.add("Date de début des soins ");
                d1.add(new Text("   " + dateDebut).setBold());
                dateContent.add(d1);

                // Paragraph d2 = new Paragraph().setFontSize(6.5f).setMargin(0);
                // d2.add("Date d'expiration ");
                // d2.add(new Text(" " + dateExp).setBold());
                // dateContent.add(d2);

                Paragraph d2 = new Paragraph().setFontSize(6.5f).setMargin(0);
                d2.add("Date d'expiration de la carte ");
                d2.add(new Text("           " + dateExp).setBold());
                dateContent.add(d2);

                dateBox.addCell(dateContent);

                Cell dateContainerCell = new Cell().setBorder(Border.NO_BORDER).setPaddingLeft(10)
                                .setVerticalAlignment(VerticalAlignment.MIDDLE);
                dateContainerCell.add(dateBox);
                versoHeader.addCell(dateContainerCell);

                document.add(versoHeader);

                // Signature en bas
                Paragraph sigText = new Paragraph("Signature et cachet du (de la) Président(e)")
                                .setFontSize(7f).setItalic().setTextAlignment(TextAlignment.CENTER).setMarginTop(40);
                document.add(sigText);

                document.close();

                return baos.toByteArray();
        }

        private Paragraph buildSimpleParagraph(String label, String value) {
                Paragraph p = new Paragraph().setFontSize(6.5f).setMargin(0).setMarginBottom(2.5f);
                p.add(label);
                p.add(new Text(value != null ? value : " ").setBold());
                return p;
        }
}