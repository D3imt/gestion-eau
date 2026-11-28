package com.gestion.eau.controller;

import com.gestion.eau.dto.BatchReleveRequest;
import com.gestion.eau.dto.ReleveIndexRequest;
import com.gestion.eau.dto.ReleveIndexResponse;
import com.gestion.eau.service.FactureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/releves")
@Tag(name = "Relevés d'Index", description = "Saisie des index (ancien et nouvel index) et calcul automatique de la consommation")
public class ReleveIndexController {

    private final FactureService factureService;

    public ReleveIndexController(FactureService factureService) {
        this.factureService = factureService;
    }

    @PostMapping
    @Operation(summary = "Saisir un index pour un appartement (calcule automatiquement la consommation et la facture individuelle)")
    public ResponseEntity<ReleveIndexResponse> enregistrerReleve(
            @Valid @RequestBody ReleveIndexRequest request,
            @RequestParam(defaultValue = "true") boolean autoGenererFacture) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(factureService.enregistrerReleve(request, autoGenererFacture));
    }

    @PostMapping("/batch")
    @Operation(summary = "Saisie groupée des index pour plusieurs appartements")
    public ResponseEntity<List<ReleveIndexResponse>> enregistrerBatchReleves(
            @Valid @RequestBody BatchReleveRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(factureService.enregistrerBatchReleves(request));
    }

    @GetMapping("/facture-globale/{idFacGlobale}")
    @Operation(summary = "Lister les relevés d'index pour une facture globale donnée")
    public ResponseEntity<List<ReleveIndexResponse>> getByFactureGlobale(@PathVariable Integer idFacGlobale) {
        return ResponseEntity.ok(factureService.getRelevesByFactureGlobale(idFacGlobale));
    }
}
