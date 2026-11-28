package com.gestion.eau;

import com.gestion.eau.dto.FactureLocResponse;
import com.gestion.eau.entity.FactureStatut;
import com.gestion.eau.service.PdfGeneratorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PdfGeneratorTest {

    private final PdfGeneratorService pdfGeneratorService = new PdfGeneratorService();

    @Test
    @DisplayName("Test Contexte Métier 5 : Génération PDF conforme avec iText 7")
    void testGenererFacturePdf() {
        FactureLocResponse facture = new FactureLocResponse();
        facture.setIdFactureLoc(1);
        facture.setLibelle("Facture d'eau 10/2026 - Appartement A101");
        facture.setMontantTotal(new BigDecimal("104.25"));
        facture.setStatut(FactureStatut.generee);
        facture.setDateGeneration(LocalDate.of(2026, 10, 27));

        facture.setNumeroAppartement("A101");
        facture.setDescriptionAppartement("T2 - 1er étage");
        facture.setMois(10);
        facture.setAnnee(2026);
        facture.setAncienIndex(new BigDecimal("120.00"));
        facture.setNouvelIndex(new BigDecimal("145.50"));
        facture.setConsommation(new BigDecimal("25.50"));
        facture.setPrixM3(new BigDecimal("3.50"));
        facture.setMontantFixe(new BigDecimal("15.00"));
        facture.setPartVariable(new BigDecimal("89.25"));

        facture.setNomLocataire("Dupont");
        facture.setPrenomLocataire("Jean");
        facture.setContactLocataire("0601020304");

        byte[] pdfBytes = pdfGeneratorService.genererFacturePdf(facture);

        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 500, "Le PDF doit contenir un volume d'octets significatif");

        // Vérifier le magic number PDF (%PDF-)
        String header = new String(pdfBytes, 0, 5);
        assertEquals("%PDF-", header, "Le fichier généré doit être un document PDF valide");
    }
}
