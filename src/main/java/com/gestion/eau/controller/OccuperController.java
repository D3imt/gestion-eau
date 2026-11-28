package com.gestion.eau.controller;

import com.gestion.eau.dto.OccuperRequest;
import com.gestion.eau.dto.OccuperResponse;
import com.gestion.eau.service.OccuperService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/occupations")
@Tag(name = "Occupations", description = "Gestion de l'occupation des appartements par les locataires")
public class OccuperController {

    private final OccuperService occuperService;

    public OccuperController(OccuperService occuperService) {
        this.occuperService = occuperService;
    }

    @GetMapping
    @Operation(summary = "Lister toutes les occupations (historique et en cours)")
    public ResponseEntity<List<OccuperResponse>> getAll() {
        return ResponseEntity.ok(occuperService.getAllOccupations());
    }

    @GetMapping("/appartement/{idAppartement}")
    @Operation(summary = "Lister les occupations d'un appartement spécifique")
    public ResponseEntity<List<OccuperResponse>> getByAppartement(@PathVariable Integer idAppartement) {
        return ResponseEntity.ok(occuperService.getOccupationsByAppartement(idAppartement));
    }

    @PostMapping
    @Operation(summary = "Assigner un locataire à un appartement")
    public ResponseEntity<OccuperResponse> assigner(@Valid @RequestBody OccuperRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(occuperService.assignerLocataire(request));
    }

    @PostMapping("/liberer")
    @Operation(summary = "Mettre fin à l'occupation d'un appartement par un locataire")
    public ResponseEntity<Void> liberer(
            @RequestParam Integer idAppartement,
            @RequestParam Integer idLocataire,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        occuperService.libererAppartement(idAppartement, idLocataire, dateDebut, dateFin);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @Operation(summary = "Supprimer un enregistrement d'occupation erroné")
    public ResponseEntity<Void> supprimer(
            @RequestParam Integer idAppartement,
            @RequestParam Integer idLocataire,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut) {
        occuperService.supprimerOccupation(idAppartement, idLocataire, dateDebut);
        return ResponseEntity.noContent().build();
    }
}
