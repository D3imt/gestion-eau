package com.gestion.eau.service;

import com.gestion.eau.dto.AppartementDto;
import com.gestion.eau.entity.Appartement;
import com.gestion.eau.entity.Occuper;
import com.gestion.eau.entity.ReleveIndex;
import com.gestion.eau.exception.BusinessException;
import com.gestion.eau.exception.ResourceNotFoundException;
import com.gestion.eau.repository.AppartementRepository;
import com.gestion.eau.repository.OccuperRepository;
import com.gestion.eau.repository.ReleveIndexRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AppartementService {

    private final AppartementRepository appartementRepository;
    private final OccuperRepository occuperRepository;
    private final ReleveIndexRepository releveIndexRepository;
    private final com.gestion.eau.repository.FactureLocRepository factureLocRepository;

    public AppartementService(AppartementRepository appartementRepository,
                              OccuperRepository occuperRepository,
                              ReleveIndexRepository releveIndexRepository,
                              com.gestion.eau.repository.FactureLocRepository factureLocRepository) {
        this.appartementRepository = appartementRepository;
        this.occuperRepository = occuperRepository;
        this.releveIndexRepository = releveIndexRepository;
        this.factureLocRepository = factureLocRepository;
    }

    @Transactional(readOnly = true)
    public List<AppartementDto> getAllAppartements() {
        return appartementRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AppartementDto getAppartementById(Integer id) {
        Appartement appartement = findEntityById(id);
        return toDto(appartement);
    }

    @Transactional
    public AppartementDto createAppartement(AppartementDto dto) {
        if (appartementRepository.existsByNumero(dto.getNumero())) {
            throw new BusinessException("Un appartement avec le numéro '" + dto.getNumero() + "' existe déjà");
        }

        Appartement appartement = new Appartement();
        appartement.setNumero(dto.getNumero().trim());
        appartement.setDescription(dto.getDescription());
        Appartement saved = appartementRepository.save(appartement);
        return toDto(saved);
    }

    @Transactional
    public AppartementDto updateAppartement(Integer id, AppartementDto dto) {
        Appartement appartement = findEntityById(id);

        if (!appartement.getNumero().equalsIgnoreCase(dto.getNumero().trim())
                && appartementRepository.existsByNumero(dto.getNumero().trim())) {
            throw new BusinessException("Un appartement avec le numéro '" + dto.getNumero() + "' existe déjà");
        }

        appartement.setNumero(dto.getNumero().trim());
        appartement.setDescription(dto.getDescription());
        Appartement updated = appartementRepository.save(appartement);
        return toDto(updated);
    }

    @Transactional
    public void deleteAppartement(Integer id) {
        Appartement appartement = findEntityById(id);

        // 1. Supprimer toutes les occupations associées à cet appartement
        List<Occuper> occupations = occuperRepository.findByAppartement_IdAppartement(id);
        if (!occupations.isEmpty()) {
            occuperRepository.deleteAll(occupations);
            occuperRepository.flush();
        }

        // 2. Supprimer les factures locataires et relevés d'index associés
        List<ReleveIndex> releves = releveIndexRepository.findByAppartement_IdAppartement(id);
        for (ReleveIndex r : releves) {
            factureLocRepository.findByReleveIndex_IdReleve(r.getIdReleve())
                    .ifPresent(fl -> {
                        factureLocRepository.delete(fl);
                        factureLocRepository.flush();
                    });
        }
        if (!releves.isEmpty()) {
            releveIndexRepository.deleteAll(releves);
            releveIndexRepository.flush();
        }

        // 3. Supprimer l'appartement proprement
        appartementRepository.delete(appartement);
        appartementRepository.flush();
    }

    public Appartement findEntityById(Integer id) {
        return appartementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appartement introuvable avec l'identifiant : " + id));
    }

    private AppartementDto toDto(Appartement entity) {
        return new AppartementDto(entity.getIdAppartement(), entity.getNumero(), entity.getDescription());
    }
}
