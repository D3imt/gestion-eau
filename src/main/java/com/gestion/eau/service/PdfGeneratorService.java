package com.gestion.eau.service;

import com.gestion.eau.dto.FactureLocResponse;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

@Service
public class PdfGeneratorService {

    // Palette de couleurs élégantes
    private static final DeviceRgb PRIMARY_COLOR = new DeviceRgb(26, 82, 118);   // Bleu pétrole profond
    private static final DeviceRgb ACCENT_COLOR = new DeviceRgb(52, 152, 219);  // Bleu azur
    private static final DeviceRgb LIGHT_BG = new DeviceRgb(240, 244, 248);     // Gris-bleu très pâle
    private static final DeviceRgb BORDER_COLOR = new DeviceRgb(200, 214, 229); // Bordure douce
    private static final DeviceRgb TEXT_DARK = new DeviceRgb(44, 62, 80);       // Texte anthracite

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public byte[] genererFacturePdf(FactureLocResponse facture) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf, PageSize.A4);
            document.setMargins(36, 40, 36, 40);

            PdfFont fontBold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont fontRegular = PdfFontFactory.createFont(StandardFonts.HELVETICA);
            PdfFont fontOblique = PdfFontFactory.createFont(StandardFonts.HELVETICA_OBLIQUE);

            // =================================================================
            // 1. En-tête : Titre et Numéro de Facture
            // =================================================================
            Table headerTable = new Table(UnitValue.createPercentArray(new float[]{60, 40}))
                    .useAllAvailableWidth()
                    .setMarginBottom(20);

            Cell leftHeader = new Cell()
                    .setBorder(Border.NO_BORDER)
                    .add(new Paragraph("GESTION LOCATIVE")
                            .setFont(fontBold)
                            .setFontSize(11)
                            .setFontColor(ACCENT_COLOR)
                            .setMarginBottom(2))
                    .add(new Paragraph("FACTURE D'EAU")
                            .setFont(fontBold)
                            .setFontSize(22)
                            .setFontColor(PRIMARY_COLOR)
                            .setMarginBottom(4))
                    .add(new Paragraph(facture.getLibelle())
                            .setFont(fontRegular)
                            .setFontSize(10)
                            .setFontColor(TEXT_DARK));

            String formattedDate = facture.getDateGeneration() != null
                    ? facture.getDateGeneration().format(DATE_FORMATTER)
                    : LocalDateNowString();

            String moisTexte = (facture.getMoisNom() != null && !facture.getMoisNom().isBlank())
                    ? facture.getMoisNom()
                    : String.format("%02d", facture.getMois());

            String devise = (facture.getDeviseSymbole() != null && !facture.getDeviseSymbole().isBlank())
                    ? facture.getDeviseSymbole()
                    : "€";

            Cell rightHeader = new Cell()
                    .setBorder(Border.NO_BORDER)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .add(new Paragraph(String.format("Facture N° : FL-%04d", facture.getIdFactureLoc()))
                            .setFont(fontBold)
                            .setFontSize(12)
                            .setFontColor(PRIMARY_COLOR))
                    .add(new Paragraph("Date d'émission : " + formattedDate)
                            .setFont(fontRegular)
                            .setFontSize(10)
                            .setFontColor(TEXT_DARK))
                    .add(new Paragraph(String.format("Période : %s %04d", moisTexte, facture.getAnnee()))
                            .setFont(fontBold)
                            .setFontSize(10)
                            .setFontColor(ACCENT_COLOR));

            headerTable.addCell(leftHeader);
            headerTable.addCell(rightHeader);
            document.add(headerTable);

            // =================================================================
            // 2. Encadré Locataire et Appartement
            // =================================================================
            Table infoTable = new Table(UnitValue.createPercentArray(new float[]{50, 50}))
                    .useAllAvailableWidth()
                    .setMarginBottom(25);

            String nomComplet;
            if (facture.getNomLocataire() != null && !facture.getNomLocataire().isBlank()) {
                String prenom = (facture.getPrenomLocataire() != null && !facture.getPrenomLocataire().isBlank())
                        ? facture.getPrenomLocataire() + " " : "";
                nomComplet = prenom + facture.getNomLocataire().toUpperCase();
            } else if (facture.getPrenomLocataire() != null && !facture.getPrenomLocataire().isBlank()) {
                nomComplet = facture.getPrenomLocataire();
            } else {
                nomComplet = "Locataire non assigné";
            }

            String contact = facture.getContactLocataire() != null ? facture.getContactLocataire() : "-";
            String descAppt = facture.getDescriptionAppartement() != null ? facture.getDescriptionAppartement() : "";

            Cell locataireCell = new Cell()
                    .setBackgroundColor(LIGHT_BG)
                    .setBorder(new SolidBorder(BORDER_COLOR, 1))
                    .setPadding(12)
                    .add(new Paragraph("DESTINATAIRE (LOCATAIRE)")
                            .setFont(fontBold)
                            .setFontSize(9)
                            .setFontColor(ACCENT_COLOR)
                            .setMarginBottom(4))
                    .add(new Paragraph(nomComplet)
                            .setFont(fontBold)
                            .setFontSize(12)
                            .setFontColor(PRIMARY_COLOR)
                            .setMarginBottom(2))
                    .add(new Paragraph("Contact : " + contact)
                            .setFont(fontRegular)
                            .setFontSize(10)
                            .setFontColor(TEXT_DARK));

            Cell apptCell = new Cell()
                    .setBackgroundColor(LIGHT_BG)
                    .setBorder(new SolidBorder(BORDER_COLOR, 1))
                    .setPadding(12)
                    .add(new Paragraph("LOGEMENT CONCERNÉ")
                            .setFont(fontBold)
                            .setFontSize(9)
                            .setFontColor(ACCENT_COLOR)
                            .setMarginBottom(4))
                    .add(new Paragraph("Appartement N° " + facture.getNumeroAppartement())
                            .setFont(fontBold)
                            .setFontSize(12)
                            .setFontColor(PRIMARY_COLOR)
                            .setMarginBottom(2))
                    .add(new Paragraph(descAppt)
                            .setFont(fontRegular)
                            .setFontSize(10)
                            .setFontColor(TEXT_DARK));

            infoTable.addCell(locataireCell);
            infoTable.addCell(apptCell);
            document.add(infoTable);

            // =================================================================
            // 3. Tableau des Index et Consommation
            // =================================================================
            document.add(new Paragraph("1. RELEVÉ DES INDEX DU COMPTEUR")
                    .setFont(fontBold)
                    .setFontSize(12)
                    .setFontColor(PRIMARY_COLOR)
                    .setMarginBottom(8));

            Table releveTable = new Table(UnitValue.createPercentArray(new float[]{34, 33, 33}))
                    .useAllAvailableWidth()
                    .setMarginBottom(20);

            // Entêtes de colonnes
            releveTable.addHeaderCell(createHeaderCell("Ancien Index", fontBold));
            releveTable.addHeaderCell(createHeaderCell("Nouvel Index", fontBold));
            releveTable.addHeaderCell(createHeaderCell("Consommation Calculée", fontBold));

            // Données
            String ancienStr = facture.getAncienIndex() != null ? facture.getAncienIndex().toPlainString() + " m³" : "0.00 m³";
            String nouvelStr = facture.getNouvelIndex() != null ? facture.getNouvelIndex().toPlainString() + " m³" : "0.00 m³";
            String consoStr = facture.getConsommation() != null ? facture.getConsommation().toPlainString() + " m³" : "0.00 m³";

            releveTable.addCell(createDataCell(ancienStr, fontRegular, TextAlignment.CENTER));
            releveTable.addCell(createDataCell(nouvelStr, fontRegular, TextAlignment.CENTER));
            releveTable.addCell(createDataCell(consoStr, fontBold, TextAlignment.CENTER, ACCENT_COLOR));

            document.add(releveTable);

            // =================================================================
            // 4. Tableau du Décompte Financier Détaillé
            // =================================================================
            document.add(new Paragraph("2. DÉCOMPTE ET CALCUL DE LA FACTURE")
                    .setFont(fontBold)
                    .setFontSize(12)
                    .setFontColor(PRIMARY_COLOR)
                    .setMarginBottom(8));

            Table calculTable = new Table(UnitValue.createPercentArray(new float[]{45, 20, 15, 20}))
                    .useAllAvailableWidth()
                    .setMarginBottom(25);

            calculTable.addHeaderCell(createHeaderCell("Désignation", fontBold));
            calculTable.addHeaderCell(createHeaderCell("Quantité", fontBold));
            calculTable.addHeaderCell(createHeaderCell("Prix Unitaire (" + devise + ")", fontBold));
            calculTable.addHeaderCell(createHeaderCell("Total (" + devise + ")", fontBold));

            // Ligne Part Variable
            String prixM3Str = facture.getPrixM3() != null ? String.format("%.2f", facture.getPrixM3()) : "0.00";
            String partVarStr = facture.getPartVariable() != null ? String.format("%.2f", facture.getPartVariable()) : "0.00";

            calculTable.addCell(createDataCell("Consommation d'eau (Part variable)", fontRegular, TextAlignment.LEFT));
            calculTable.addCell(createDataCell(consoStr, fontRegular, TextAlignment.CENTER));
            calculTable.addCell(createDataCell(prixM3Str + " " + devise, fontRegular, TextAlignment.RIGHT));
            calculTable.addCell(createDataCell(partVarStr + " " + devise, fontRegular, TextAlignment.RIGHT));

            // Ligne Part Fixe
            String montantFixeStr = facture.getMontantFixe() != null ? String.format("%.2f", facture.getMontantFixe()) : "0.00";
            calculTable.addCell(createDataCell("Frais fixes (TVA + Location compteur)", fontRegular, TextAlignment.LEFT));
            calculTable.addCell(createDataCell("Forfait mensuel", fontRegular, TextAlignment.CENTER));
            calculTable.addCell(createDataCell(montantFixeStr + " " + devise, fontRegular, TextAlignment.RIGHT));
            calculTable.addCell(createDataCell(montantFixeStr + " " + devise, fontRegular, TextAlignment.RIGHT));

            // Ligne Total Général
            String totalStr = facture.getMontantTotal() != null ? String.format("%.2f", facture.getMontantTotal()) : "0.00";

            Cell totalLabelCell = new Cell(1, 3)
                    .setBackgroundColor(LIGHT_BG)
                    .setBorder(new SolidBorder(BORDER_COLOR, 1))
                    .setPadding(8)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .add(new Paragraph("MONTANT TOTAL À PAYER :")
                            .setFont(fontBold)
                            .setFontSize(11)
                            .setFontColor(PRIMARY_COLOR));

            Cell totalValueCell = new Cell()
                    .setBackgroundColor(LIGHT_BG)
                    .setBorder(new SolidBorder(BORDER_COLOR, 1))
                    .setPadding(8)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .add(new Paragraph(totalStr + " " + devise)
                            .setFont(fontBold)
                            .setFontSize(13)
                            .setFontColor(PRIMARY_COLOR));

            calculTable.addCell(totalLabelCell);
            calculTable.addCell(totalValueCell);

            document.add(calculTable);

            // =================================================================
            // 5. Statut et Informations de règlement
            // =================================================================
            String statutLabel = (facture.getStatut() != null && facture.getStatut().name().equalsIgnoreCase("archivee"))
                    ? "STATUT : FACTURE ARCHIVÉE"
                    : "STATUT : FACTURE ÉMISE - EN ATTENTE DE RÈGLEMENT";

            Table footerTable = new Table(UnitValue.createPercentArray(new float[]{100}))
                    .useAllAvailableWidth()
                    .setMarginTop(15);

            Cell footerCell = new Cell()
                    .setBorder(new SolidBorder(BORDER_COLOR, 1))
                    .setBackgroundColor(new DeviceRgb(249, 250, 251))
                    .setPadding(10)
                    .add(new Paragraph(statutLabel)
                            .setFont(fontBold)
                            .setFontSize(10)
                            .setFontColor(PRIMARY_COLOR)
                            .setTextAlignment(TextAlignment.CENTER))
                    .add(new Paragraph("Cette facture est établie d'après les index réels du compteur d'eau individuel.")
                            .setFont(fontOblique)
                            .setFontSize(9)
                            .setFontColor(ColorConstants.GRAY)
                            .setTextAlignment(TextAlignment.CENTER)
                            .setMarginTop(4))
                    .add(new Paragraph("Merci de procéder au règlement selon les modalités convenues dans votre contrat de bail.")
                            .setFont(fontRegular)
                            .setFontSize(9)
                            .setFontColor(TEXT_DARK)
                            .setTextAlignment(TextAlignment.CENTER)
                            .setMarginTop(2));

            footerTable.addCell(footerCell);
            document.add(footerTable);

            document.close();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la génération du document PDF de la facture : " + e.getMessage(), e);
        }
    }

    private Cell createHeaderCell(String text, PdfFont font) {
        return new Cell()
                .setBackgroundColor(PRIMARY_COLOR)
                .setBorder(new SolidBorder(PRIMARY_COLOR, 1))
                .setPadding(7)
                .setTextAlignment(TextAlignment.CENTER)
                .add(new Paragraph(text)
                        .setFont(font)
                        .setFontSize(10)
                        .setFontColor(ColorConstants.WHITE));
    }

    private Cell createDataCell(String text, PdfFont font, TextAlignment alignment) {
        return createDataCell(text, font, alignment, TEXT_DARK);
    }

    private Cell createDataCell(String text, PdfFont font, TextAlignment alignment, DeviceRgb color) {
        return new Cell()
                .setBorder(new SolidBorder(BORDER_COLOR, 1))
                .setPadding(6)
                .setTextAlignment(alignment)
                .add(new Paragraph(text)
                        .setFont(font)
                        .setFontSize(10)
                        .setFontColor(color));
    }

    private String LocalDateNowString() {
        return java.time.LocalDate.now().format(DATE_FORMATTER);
    }
}
