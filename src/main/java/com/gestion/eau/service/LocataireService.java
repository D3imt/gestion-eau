package com.gestion.eau.service;

import com.gestion.eau.dto.LocataireDto;
import com.gestion.eau.entity.Locataire;
import com.gestion.eau.exception.ResourceNotFoundException;
import com.gestion.eau.repository.LocataireRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LocataireService {

    private final LocataireRepository locataireRepository;
    private final com.gestion.eau.repository.OccuperRepository occuperRepository;
    private final com.gestion.eau.repository.FactureLocRepository factureLocRepository;

    public LocataireService(LocataireRepository locataireRepository,
                            com.gestion.eau.repository.OccuperRepository occuperRepository,
                            com.gestion.eau.repository.FactureLocRepository factureLocRepository) {
        this.locataireRepository = locataireRepository;
        this.occuperRepository = occuperRepository;
        this.factureLocRepository = factureLocRepository;
    }

    @Transactional(readOnly = true)
    public List<LocataireDto> getAllLocataires() {
        return locataireRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LocataireDto getLocataireById(Integer id) {
        Locataire locataire = findEntityById(id);
        return toDto(locataire);
    }

    @Transactional
    public LocataireDto createLocataire(LocataireDto dto) {
        Locataire locataire = new Locataire();
        locataire.setNom(dto.getNom());
        locataire.setPrenom(dto.getPrenom());
        locataire.setContact(dto.getContact());
        Locataire saved = locataireRepository.save(locataire);
        return toDto(saved);
    }

    @Transactional
    public LocataireDto updateLocataire(Integer id, LocataireDto dto) {
        Locataire locataire = findEntityById(id);
        locataire.setNom(dto.getNom());
        locataire.setPrenom(dto.getPrenom());
        locataire.setContact(dto.getContact());
        Locataire updated = locataireRepository.save(locataire);
        return toDto(updated);
    }

    @Transactional
    public void deleteLocataire(Integer id) {
        Locataire locataire = findEntityById(id);

        // 1. Détacher les factures historiques de ce locataire tout en conservant son nom/prénom/contact
        List<com.gestion.eau.entity.FactureLoc> factures = factureLocRepository.findByLocataire_IdLocataire(id);
        for (com.gestion.eau.entity.FactureLoc f : factures) {
            f.setLocataire(null);
        }
        if (!factures.isEmpty()) {
            factureLocRepository.saveAll(factures);
            factureLocRepository.flush();
        }

        // 2. Supprimer automatiquement les enregistrements d'occupation associés à ce locataire
        List<com.gestion.eau.entity.Occuper> occupations = occuperRepository.findByLocataire_IdLocataire(id);
        if (!occupations.isEmpty()) {
            occuperRepository.deleteAll(occupations);
            occuperRepository.flush();
        }

        // 3. Supprimer le locataire
        locataireRepository.delete(locataire);
        locataireRepository.flush();
    }

    public Locataire findEntityById(Integer id) {
        return locataireRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Locataire introuvable avec l'identifiant : " + id));
    }

    private LocataireDto toDto(Locataire entity) {
        return new LocataireDto(entity.getIdLocataire(), entity.getNom(), entity.getPrenom(), entity.getContact());
    }
}
