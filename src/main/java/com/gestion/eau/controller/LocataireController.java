package com.gestion.eau.controller;

import com.gestion.eau.dto.LocataireDto;
import com.gestion.eau.service.LocataireService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locataires")
@Tag(name = "Locataires", description = "Gestion des locataires")
public class LocataireController {

    private final LocataireService locataireService;

    public LocataireController(LocataireService locataireService) {
        this.locataireService = locataireService;
    }

    @GetMapping
    @Operation(summary = "Lister tous les locataires")
    public ResponseEntity<List<LocataireDto>> getAll() {
        return ResponseEntity.ok(locataireService.getAllLocataires());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un locataire par son identifiant")
    public ResponseEntity<LocataireDto> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(locataireService.getLocataireById(id));
    }

    @PostMapping
    @Operation(summary = "Créer un nouveau locataire")
    public ResponseEntity<LocataireDto> create(@Valid @RequestBody LocataireDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(locataireService.createLocataire(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un locataire")
    public ResponseEntity<LocataireDto> update(@PathVariable Integer id, @Valid @RequestBody LocataireDto dto) {
        return ResponseEntity.ok(locataireService.updateLocataire(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un locataire")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        locataireService.deleteLocataire(id);
        return ResponseEntity.noContent().build();
    }
}
