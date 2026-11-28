package com.gestion.eau.controller;

import com.gestion.eau.dto.AppartementDto;
import com.gestion.eau.service.AppartementService;
import com.gestion.eau.service.FactureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appartements")
@Tag(name = "Appartements", description = "Gestion des appartements locatifs")
public class AppartementController {

    private final AppartementService appartementService;
    private final FactureService factureService;

    public AppartementController(AppartementService appartementService, FactureService factureService) {
        this.appartementService = appartementService;
        this.factureService = factureService;
    }

    @GetMapping
    @Operation(summary = "Lister tous les appartements")
    public ResponseEntity<List<AppartementDto>> getAll() {
        return ResponseEntity.ok(appartementService.getAllAppartements());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un appartement par son identifiant")
    public ResponseEntity<AppartementDto> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(appartementService.getAppartementById(id));
    }

    @PostMapping
    @Operation(summary = "Créer un nouvel appartement")
    public ResponseEntity<AppartementDto> create(@Valid @RequestBody AppartementDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(appartementService.createAppartement(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un appartement existant")
    public ResponseEntity<AppartementDto> update(@PathVariable Integer id, @Valid @RequestBody AppartementDto dto) {
        return ResponseEntity.ok(appartementService.updateAppartement(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un appartement")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        appartementService.deleteAppartement(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/dernier-index")
    @Operation(summary = "Récupérer le dernier index relevé pour un appartement (pour préremplir l'ancien index)")
    public ResponseEntity<Map<String, BigDecimal>> getDernierIndex(@PathVariable Integer id) {
        BigDecimal dernierIndex = factureService.getDernierIndexPourAppartement(id);
        return ResponseEntity.ok(Map.of("dernierIndex", dernierIndex));
    }
}
