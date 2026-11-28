package com.gestion.eau.controller;

import com.gestion.eau.dto.FactureGlobaleRequest;
import com.gestion.eau.dto.FactureGlobaleResponse;
import com.gestion.eau.service.FactureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/factures-globales")
@Tag(name = "Factures Globales", description = "Gestion des factures globales mensuelles (prix du m³, montant fixe)")
public class FactureGlobaleController {

    private final FactureService factureService;

    public FactureService getFactureService() {
        return factureService;
    }

    public FactureGlobaleController(FactureService factureService) {
        this.factureService = factureService;
    }

    @GetMapping
    @Operation(summary = "Lister toutes les factures globales")
    public ResponseEntity<List<FactureGlobaleResponse>> getAll() {
        return ResponseEntity.ok(factureService.getAllFacturesGlobales());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une facture globale par son identifiant")
    public ResponseEntity<FactureGlobaleResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(factureService.getFactureGlobaleById(id));
    }

    @PostMapping
    @Operation(summary = "Enregistrer une facture globale pour un mois donné (prix du m³, montant fixe TVA + compteur)")
    public ResponseEntity<FactureGlobaleResponse> create(@Valid @RequestBody FactureGlobaleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(factureService.creerFactureGlobale(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour une facture globale")
    public ResponseEntity<FactureGlobaleResponse> update(@PathVariable Integer id,
                                                         @Valid @RequestBody FactureGlobaleRequest request) {
        return ResponseEntity.ok(factureService.updateFactureGlobale(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une facture globale")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        factureService.deleteFactureGlobale(id);
        return ResponseEntity.noContent().build();
    }
}
