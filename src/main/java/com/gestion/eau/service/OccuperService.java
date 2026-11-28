package com.gestion.eau.service;

import com.gestion.eau.dto.OccuperRequest;
import com.gestion.eau.dto.OccuperResponse;
import com.gestion.eau.entity.Appartement;
import com.gestion.eau.entity.Locataire;
import com.gestion.eau.entity.Occuper;
import com.gestion.eau.entity.OccuperId;
import com.gestion.eau.exception.BusinessException;
import com.gestion.eau.exception.ResourceNotFoundException;
import com.gestion.eau.repository.OccuperRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OccuperService {

    private final OccuperRepository occuperRepository;
    private final AppartementService appartementService;
    private final LocataireService locataireService;

    public OccuperService(OccuperRepository occuperRepository,
                          AppartementService appartementService,
                          LocataireService locataireService) {
        this.occuperRepository = occuperRepository;
        this.appartementService = appartementService;
        this.locataireService = locataireService;
    }

    @Transactional(readOnly = true)
    public List<OccuperResponse> getAllOccupations() {
        return occuperRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OccuperResponse> getOccupationsByAppartement(Integer idAppartement) {
        return occuperRepository.findByAppartement_IdAppartement(idAppartement).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<Locataire> getLocataireActif(Integer idAppartement, LocalDate date) {
        return occuperRepository.findActiveOccupation(idAppartement, date)
                .map(Occuper::getLocataire);
    }

    @Transactional(readOnly = true)
    public Optional<Locataire> getLocatairePourPeriode(Integer idAppartement, Integer mois, Integer annee) {
        LocalDate debutMois = LocalDate.of(annee, mois, 1);
        LocalDate finMois = debutMois.withDayOfMonth(debutMois.lengthOfMonth());

        // Recherche stricte et fidèle : seul le locataire dont le bail couvrait le mois de facturation
        List<Occuper> occupations = occuperRepository.findOccupationsForMonth(idAppartement, debutMois, finMois);
        if (!occupations.isEmpty()) {
            return Optional.of(occupations.get(0).getLocataire());
        }

        return Optional.empty();
    }

    @Transactional(readOnly = true)
    public long countAppartementsOccupes(Integer mois, Integer annee) {
        LocalDate debutMois = LocalDate.of(annee, mois, 1);
        LocalDate finMois = debutMois.withDayOfMonth(debutMois.lengthOfMonth());
        long count = occuperRepository.countOccupiedAppartementsForMonth(debutMois, finMois);
        if (count > 0) {
            return count;
        }
        // Si aucun sur le mois strict, vérifier les occupations actives aujourd'hui
        long countNow = occuperRepository.countActiveOccupiedAppartementsNow(LocalDate.now());
        if (countNow > 0) {
            return countNow;
        }
        // Si toujours 0, compter toutes les occupations en cours (dateFin == null)
        return occuperRepository.findAll().stream()
                .filter(o -> o.getDateFin() == null)
                .map(o -> o.getAppartement().getIdAppartement())
                .distinct()
                .count();
    }

    @Transactional
    public OccuperResponse assignerLocataire(OccuperRequest request) {
        if (request.getDateDebut() == null) {
            throw new BusinessException("La date de début de bail est obligatoire");
        }
        if (request.getDateFin() != null && request.getDateFin().isBefore(request.getDateDebut())) {
            throw new BusinessException("La date de fin ne peut être antérieure à la date de début");
        }

        Appartement appartement = appartementService.findEntityById(request.getIdAppartement());
        Locataire locataire = locataireService.findEntityById(request.getIdLocataire());

        // Contrôle de disponibilité : l'appartement ne doit pas déjà être occupé sur cette période
        LocalDate debut = request.getDateDebut();
        LocalDate fin = request.getDateFin();

        boolean alreadyOccupied = occuperRepository.findByAppartement_IdAppartement(request.getIdAppartement())
                .stream()
                .anyMatch(o -> {
                    LocalDate oDebut = o.getId().getDateDebut();
                    LocalDate oFin = o.getDateFin();
                    boolean overlapDebut = (fin == null || !oDebut.isAfter(fin));
                    boolean overlapFin = (oFin == null || !oFin.isBefore(debut));
                    return overlapDebut && overlapFin;
                });

        if (alreadyOccupied) {
            throw new BusinessException("L'appartement " + appartement.getNumero() + " est actuellement déjà assigné ou occupé sur cette période.");
        }

        OccuperId id = new OccuperId(request.getIdAppartement(), request.getIdLocataire(), request.getDateDebut());
        Occuper occuper = new Occuper(id, appartement, locataire, request.getDateFin());
        Occuper saved = occuperRepository.save(occuper);

        return toResponse(saved);
    }

    @Transactional
    public void libererAppartement(Integer idAppartement, Integer idLocataire, LocalDate dateDebut, LocalDate dateFin) {
        OccuperId id = new OccuperId(idAppartement, idLocataire, dateDebut);
        Occuper occuper = occuperRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Occupation introuvable"));

        occuper.setDateFin(dateFin != null ? dateFin : LocalDate.now());
        occuperRepository.save(occuper);
    }

    @Transactional
    public void supprimerOccupation(Integer idAppartement, Integer idLocataire, LocalDate dateDebut) {
        OccuperId id = new OccuperId(idAppartement, idLocataire, dateDebut);
        occuperRepository.deleteById(id);
        occuperRepository.flush();
    }

    private OccuperResponse toResponse(Occuper entity) {
        LocalDate now = LocalDate.now();
        boolean actif = (entity.getId().getDateDebut() == null || !entity.getId().getDateDebut().isAfter(now))
                && (entity.getDateFin() == null || !entity.getDateFin().isBefore(now));

        return new OccuperResponse(
                entity.getAppartement().getIdAppartement(),
                entity.getAppartement().getNumero(),
                entity.getLocataire().getIdLocataire(),
                entity.getLocataire().getNom(),
                entity.getLocataire().getPrenom(),
                entity.getLocataire().getContact(),
                entity.getId().getDateDebut(),
                entity.getDateFin(),
                actif
        );
    }
}
