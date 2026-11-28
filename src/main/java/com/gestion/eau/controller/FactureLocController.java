package com.gestion.eau.controller;

import com.gestion.eau.dto.FactureLocResponse;
import com.gestion.eau.entity.FactureStatut;
import com.gestion.eau.service.FactureService;
import com.gestion.eau.service.PdfGeneratorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/factures-locataires")
@Tag(name = "Factures Locataires", description = "Calcul, gestion et téléchargement PDF des factures individuelles")
public class FactureLocController {

    private final FactureService factureService;
    private final PdfGeneratorService pdfGeneratorService;

    public FactureLocController(FactureService factureService, PdfGeneratorService pdfGeneratorService) {
        this.factureService = factureService;
        this.pdfGeneratorService = pdfGeneratorService;
    }

    @GetMapping
    @Operation(summary = "Lister toutes les factures individuelles des locataires")
    public ResponseEntity<List<FactureLocResponse>> getAll() {
        return ResponseEntity.ok(factureService.getAllFacturesLocataires());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir les détails d'une facture locataire par son id")
    public ResponseEntity<FactureLocResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(factureService.getFactureLocataireById(id));
    }

    @PostMapping("/generer/{idReleve}")
    @Operation(summary = "Calculer et générer la facture individuelle pour un relevé spécifique")
    public ResponseEntity<FactureLocResponse> genererPourReleve(@PathVariable Integer idReleve) {
        return ResponseEntity.ok(factureService.genererFactureLocataire(idReleve));
    }

    @PostMapping("/generer-globale/{idFacGlobale}")
    @Operation(summary = "Calculer et générer en bloc toutes les factures individuelles d'une facture globale")
    public ResponseEntity<List<FactureLocResponse>> genererToutesPourGlobale(@PathVariable Integer idFacGlobale) {
        return ResponseEntity.ok(factureService.genererToutesFacturesPourGlobale(idFacGlobale));
    }

    @PatchMapping("/{id}/statut")
    @Operation(summary = "Mettre à jour le statut d'une facture ('generee' ou 'archivee')")
    public ResponseEntity<FactureLocResponse> changerStatut(
            @PathVariable Integer id,
            @RequestParam FactureStatut statut) {
        return ResponseEntity.ok(factureService.changerStatutFacture(id, statut));
    }

    @GetMapping("/{id}/pdf")
    @Operation(summary = "Générer et télécharger la facture au format PDF (iText 7)")
    public ResponseEntity<byte[]> telechargerPdf(@PathVariable Integer id) {
        FactureLocResponse facture = factureService.getFactureLocataireById(id);
        byte[] pdfBytes = pdfGeneratorService.genererFacturePdf(facture);

        String filename = String.format("facture_eau_%02d_%04d_appt_%s.pdf",
                facture.getMois(),
                facture.getAnnee(),
                facture.getNumeroAppartement());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("inline", filename);
        headers.setContentLength(pdfBytes.length);

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }
}
