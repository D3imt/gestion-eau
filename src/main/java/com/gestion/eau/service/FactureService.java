package com.gestion.eau.service;

import com.gestion.eau.dto.*;
import com.gestion.eau.entity.*;
import com.gestion.eau.exception.BusinessException;
import com.gestion.eau.exception.ResourceNotFoundException;
import com.gestion.eau.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FactureService {

    private final FactureGlobaleRepository factureGlobaleRepository;
    private final ReleveIndexRepository releveIndexRepository;
    private final FactureLocRepository factureLocRepository;
    private final AppartementRepository appartementRepository;
    private final OccuperService occuperService;

    public FactureService(FactureGlobaleRepository factureGlobaleRepository,
                          ReleveIndexRepository releveIndexRepository,
                          FactureLocRepository factureLocRepository,
                          AppartementRepository appartementRepository,
                          OccuperService occuperService) {
        this.factureGlobaleRepository = factureGlobaleRepository;
        this.releveIndexRepository = releveIndexRepository;
        this.factureLocRepository = factureLocRepository;
        this.appartementRepository = appartementRepository;
        this.occuperService = occuperService;
    }

    // =========================================================================
    // 1. Factures Globales
    // =========================================================================

    @Transactional
    public FactureGlobaleResponse creerFactureGlobale(FactureGlobaleRequest request) {
        if (factureGlobaleRepository.existsByMoisAndAnnee(request.getMois(), request.getAnnee())) {
            throw new BusinessException("Une facture globale existe déjà pour le mois "
                    + request.getMois() + "/" + request.getAnnee());
        }

        FactureGlobale facture = new FactureGlobale();
        facture.setMois(request.getMois());
        facture.setAnnee(request.getAnnee());
        facture.setPrixM3(request.getPrixM3().setScale(2, RoundingMode.HALF_UP));
        facture.setMontantlocCompteurTva(request.getMontantlocCompteurTva().setScale(2, RoundingMode.HALF_UP));
        facture.setDevise(request.getDevise());

        FactureGlobale saved = factureGlobaleRepository.save(facture);
        return toFactureGlobaleResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FactureGlobaleResponse> getAllFacturesGlobales() {
        return factureGlobaleRepository.findAllByOrderByAnneeDescMoisDesc().stream()
                .map(this::toFactureGlobaleResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FactureGlobaleResponse getFactureGlobaleById(Integer id) {
        FactureGlobale fg = findFactureGlobaleEntity(id);
        return toFactureGlobaleResponse(fg);
    }

    @Transactional
    public FactureGlobaleResponse updateFactureGlobale(Integer id, FactureGlobaleRequest request) {
        FactureGlobale fg = findFactureGlobaleEntity(id);

        if ((!fg.getMois().equals(request.getMois()) || !fg.getAnnee().equals(request.getAnnee()))
                && factureGlobaleRepository.existsByMoisAndAnnee(request.getMois(), request.getAnnee())) {
            throw new BusinessException("Une facture globale existe déjà pour le mois "
                    + request.getMois() + "/" + request.getAnnee());
        }

        fg.setMois(request.getMois());
        fg.setAnnee(request.getAnnee());
        fg.setPrixM3(request.getPrixM3().setScale(2, RoundingMode.HALF_UP));
        fg.setMontantlocCompteurTva(request.getMontantlocCompteurTva().setScale(2, RoundingMode.HALF_UP));
        if (request.getDevise() != null && !request.getDevise().isBlank()) {
            fg.setDevise(request.getDevise());
        }

        FactureGlobale updated = factureGlobaleRepository.save(fg);

        // Recalculer les factures locataires associées si les tarifs ont changé
        recalculerFacturesPourGlobale(updated);

        return toFactureGlobaleResponse(updated);
    }

    @Transactional
    public void deleteFactureGlobale(Integer id) {
        FactureGlobale fg = findFactureGlobaleEntity(id);
        List<ReleveIndex> releves = releveIndexRepository.findByFactureGlobale_IdFacGlobale(id);
        for (ReleveIndex r : releves) {
            factureLocRepository.findByReleveIndex_IdReleve(r.getIdReleve())
                    .ifPresent(factureLocRepository::delete);
            releveIndexRepository.delete(r);
        }
        factureGlobaleRepository.delete(fg);
    }

    // =========================================================================
    // 2. Relevés d'index & Calcul automatique de consommation
    // =========================================================================

    @Transactional
    public ReleveIndexResponse enregistrerReleve(ReleveIndexRequest request, boolean autoGenererFactureLoc) {
        if (request.getNouvelIndex().compareTo(request.getAncienIndex()) < 0) {
            throw new BusinessException("Le nouvel index (" + request.getNouvelIndex()
                    + ") ne peut pas être inférieur à l'ancien index (" + request.getAncienIndex() + ")");
        }

        Appartement appartement = appartementRepository.findById(request.getIdAppartement())
                .orElseThrow(() -> new ResourceNotFoundException("Appartement introuvable avec l'id : " + request.getIdAppartement()));

        FactureGlobale factureGlobale = findFactureGlobaleEntity(request.getIdFacGlobale());

        // Calcul automatique de la consommation
        BigDecimal consommation = request.getNouvelIndex().subtract(request.getAncienIndex()).setScale(2, RoundingMode.HALF_UP);

        // Vérifier si un relevé existe déjà pour cet appartement sur cette facture globale
        Optional<ReleveIndex> existingReleve = releveIndexRepository
                .findByFactureGlobale_IdFacGlobaleAndAppartement_IdAppartement(
                        factureGlobale.getIdFacGlobale(), appartement.getIdAppartement());

        ReleveIndex releve;
        if (existingReleve.isPresent()) {
            releve = existingReleve.get();
            releve.setAncienIndex(request.getAncienIndex().setScale(2, RoundingMode.HALF_UP));
            releve.setNouvelIndex(request.getNouvelIndex().setScale(2, RoundingMode.HALF_UP));
            releve.setConsommation(consommation);
        } else {
            releve = new ReleveIndex(null, appartement, factureGlobale,
                    request.getAncienIndex().setScale(2, RoundingMode.HALF_UP),
                    request.getNouvelIndex().setScale(2, RoundingMode.HALF_UP),
                    consommation);
        }

        ReleveIndex savedReleve = releveIndexRepository.save(releve);

        // Génération automatique de la facture locataire associée si demandée
        if (autoGenererFactureLoc) {
            calculerEtSauvegarderFactureLoc(savedReleve);
        }

        return toReleveIndexResponse(savedReleve);
    }

    @Transactional
    public List<ReleveIndexResponse> enregistrerBatchReleves(BatchReleveRequest request) {
        List<ReleveIndexResponse> results = new ArrayList<>();
        for (BatchReleveItemDto item : request.getReleves()) {
            ReleveIndexRequest r = new ReleveIndexRequest(
                    item.getIdAppartement(),
                    request.getIdFacGlobale(),
                    item.getAncienIndex(),
                    item.getNouvelIndex()
            );
            results.add(enregistrerReleve(r, true));
        }
        return results;
    }

    @Transactional(readOnly = true)
    public List<ReleveIndexResponse> getRelevesByFactureGlobale(Integer idFacGlobale) {
        return releveIndexRepository.findByFactureGlobale_IdFacGlobale(idFacGlobale).stream()
                .map(this::toReleveIndexResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BigDecimal getDernierIndexPourAppartement(Integer idAppartement) {
        return releveIndexRepository.findLatestReleveForAppartement(idAppartement)
                .map(ReleveIndex::getNouvelIndex)
                .orElse(BigDecimal.ZERO);
    }

    // =========================================================================
    // 3. Calcul & Gestion de la Facture Individuelle Locataire
    // Formule : Montant Total = (Consommation × Prix du m³) + Montant Fixe
    // =========================================================================

    @Transactional
    public FactureLocResponse genererFactureLocataire(Integer idReleve) {
        ReleveIndex releve = releveIndexRepository.findById(idReleve)
                .orElseThrow(() -> new ResourceNotFoundException("Relevé d'index introuvable avec l'id : " + idReleve));
        FactureLoc fl = calculerEtSauvegarderFactureLoc(releve);
        return toFactureLocResponse(fl);
    }

    @Transactional
    public List<FactureLocResponse> genererToutesFacturesPourGlobale(Integer idFacGlobale) {
        List<ReleveIndex> releves = releveIndexRepository.findByFactureGlobale_IdFacGlobale(idFacGlobale);
        List<FactureLocResponse> responses = new ArrayList<>();
        for (ReleveIndex r : releves) {
            FactureLoc fl = calculerEtSauvegarderFactureLoc(r);
            responses.add(toFactureLocResponse(fl));
        }
        return responses;
    }

    @Transactional
    public FactureLoc calculerEtSauvegarderFactureLoc(ReleveIndex releve) {
        FactureGlobale fg = releve.getFactureGlobale();

        // 1. Calcul Part Variable = Consommation * Prix du m³
        BigDecimal partVariable = releve.getConsommation().multiply(fg.getPrixM3()).setScale(2, RoundingMode.HALF_UP);

        // 2. Calcul Taxe Locataire : taxe_loc = taxe_totale / (nbre_apparts_occupes + 1)
        long nbreAppartsOccupes = occuperService.countAppartementsOccupes(fg.getMois(), fg.getAnnee());
        long diviseur = nbreAppartsOccupes + 1;
        BigDecimal taxeLoc = fg.getMontantlocCompteurTva()
                .divide(BigDecimal.valueOf(diviseur), 2, RoundingMode.HALF_UP);

        // 3. Montant Total = Part Variable + taxe_loc
        BigDecimal montantTotal = partVariable.add(taxeLoc).setScale(2, RoundingMode.HALF_UP);

        // 4. Libellé automatique avec nom du mois en clair
        String libelle = String.format("Facture d'eau %s %04d - Appartement %s",
                getNomMois(fg.getMois()), fg.getAnnee(), releve.getAppartement().getNumero());

        // 5. Création ou mise à jour de FactureLoc
        FactureLoc factureLoc = factureLocRepository.findByReleveIndex_IdReleve(releve.getIdReleve())
                .orElse(new FactureLoc());

        factureLoc.setReleveIndex(releve);
        factureLoc.setLibelle(libelle);
        factureLoc.setMontantTotal(montantTotal);
        if (factureLoc.getStatut() == null) {
            factureLoc.setStatut(FactureStatut.generee);
        }
        factureLoc.setDateGeneration(LocalDate.now());

        // 6. Associer et figer le locataire occupant effectif durant ce mois de facturation
        Optional<Locataire> locOpt = occuperService.getLocatairePourPeriode(
                releve.getAppartement().getIdAppartement(), fg.getMois(), fg.getAnnee());
        if (locOpt.isPresent()) {
            Locataire loc = locOpt.get();
            factureLoc.setLocataire(loc);
            factureLoc.setNomLocataire(loc.getNom());
            factureLoc.setPrenomLocataire(loc.getPrenom());
            factureLoc.setContactLocataire(loc.getContact());
        } else {
            // Aucun locataire n'occupait cet appartement sur ce mois précis (logement vacant)
            factureLoc.setLocataire(null);
            factureLoc.setNomLocataire(null);
            factureLoc.setPrenomLocataire(null);
            factureLoc.setContactLocataire(null);
        }

        return factureLocRepository.save(factureLoc);
    }

    @Transactional
    public FactureLocResponse changerStatutFacture(Integer idFactureLoc, FactureStatut nouveauStatut) {
        FactureLoc facture = factureLocRepository.findByIdWithDetails(idFactureLoc)
                .orElseThrow(() -> new ResourceNotFoundException("Facture locataire introuvable : " + idFactureLoc));
        facture.setStatut(nouveauStatut);
        FactureLoc updated = factureLocRepository.save(facture);
        return toFactureLocResponse(updated);
    }

    @Transactional(readOnly = true)
    public List<FactureLocResponse> getAllFacturesLocataires() {
        return factureLocRepository.findAllWithDetails().stream()
                .map(this::toFactureLocResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FactureLocResponse getFactureLocataireById(Integer id) {
        FactureLoc f = factureLocRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facture locataire introuvable avec l'id : " + id));
        return toFactureLocResponse(f);
    }

    @Transactional(readOnly = true)
    public FactureLoc getFactureLocataireEntity(Integer id) {
        return factureLocRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facture locataire introuvable avec l'id : " + id));
    }

    private void recalculerFacturesPourGlobale(FactureGlobale fg) {
        List<ReleveIndex> releves = releveIndexRepository.findByFactureGlobale_IdFacGlobale(fg.getIdFacGlobale());
        for (ReleveIndex r : releves) {
            if (factureLocRepository.existsByReleveIndex_IdReleve(r.getIdReleve())) {
                calculerEtSauvegarderFactureLoc(r);
            }
        }
    }

    public FactureGlobale findFactureGlobaleEntity(Integer id) {
        return factureGlobaleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facture globale introuvable avec l'id : " + id));
    }

    // =========================================================================
    // Helpers de conversion DTO & Utilitaires
    // =========================================================================

    public static String getNomMois(Integer mois) {
        if (mois == null || mois < 1 || mois > 12) return "";
        return switch (mois) {
            case 1 -> "Janvier";
            case 2 -> "Février";
            case 3 -> "Mars";
            case 4 -> "Avril";
            case 5 -> "Mai";
            case 6 -> "Juin";
            case 7 -> "Juillet";
            case 8 -> "Août";
            case 9 -> "Septembre";
            case 10 -> "Octobre";
            case 11 -> "Novembre";
            case 12 -> "Décembre";
            default -> "";
        };
    }

    public FactureGlobaleResponse toFactureGlobaleResponse(FactureGlobale entity) {
        List<ReleveIndex> releves = releveIndexRepository.findByFactureGlobale_IdFacGlobale(entity.getIdFacGlobale());
        long facturesGenerees = releves.stream()
                .filter(r -> factureLocRepository.existsByReleveIndex_IdReleve(r.getIdReleve()))
                .count();

        return new FactureGlobaleResponse(
                entity.getIdFacGlobale(),
                entity.getMois(),
                getNomMois(entity.getMois()),
                entity.getAnnee(),
                entity.getPrixM3(),
                entity.getMontantlocCompteurTva(),
                entity.getDevise(),
                releves.size(),
                facturesGenerees
        );
    }

    public ReleveIndexResponse toReleveIndexResponse(ReleveIndex entity) {
        Optional<FactureLoc> flOpt = factureLocRepository.findByReleveIndex_IdReleve(entity.getIdReleve());
        FactureGlobale fg = entity.getFactureGlobale();
        String devise = fg.getDevise();
        String symbole = FactureGlobaleResponse.getSymbolePourDevise(devise);

        return new ReleveIndexResponse(
                entity.getIdReleve(),
                entity.getAppartement().getIdAppartement(),
                entity.getAppartement().getNumero(),
                entity.getAppartement().getDescription(),
                fg.getIdFacGlobale(),
                fg.getMois(),
                getNomMois(fg.getMois()),
                fg.getAnnee(),
                entity.getAncienIndex(),
                entity.getNouvelIndex(),
                entity.getConsommation(),
                flOpt.isPresent(),
                flOpt.map(FactureLoc::getIdFactureLoc).orElse(null),
                flOpt.map(FactureLoc::getMontantTotal).orElse(null),
                devise,
                symbole
        );
    }

    public FactureLocResponse toFactureLocResponse(FactureLoc entity) {
        ReleveIndex releve = entity.getReleveIndex();
        Appartement appt = releve.getAppartement();
        FactureGlobale fg = releve.getFactureGlobale();

        FactureLocResponse res = new FactureLocResponse();
        res.setIdFactureLoc(entity.getIdFactureLoc());
        res.setIdReleve(releve.getIdReleve());
        res.setLibelle(entity.getLibelle());
        res.setMontantTotal(entity.getMontantTotal());
        res.setStatut(entity.getStatut());
        res.setDateGeneration(entity.getDateGeneration());

        res.setIdAppartement(appt.getIdAppartement());
        res.setNumeroAppartement(appt.getNumero());
        res.setDescriptionAppartement(appt.getDescription());

        res.setMois(fg.getMois());
        res.setMoisNom(getNomMois(fg.getMois()));
        res.setAnnee(fg.getAnnee());
        res.setPrixM3(fg.getPrixM3());
        res.setDevise(fg.getDevise());

        BigDecimal partVar = releve.getConsommation().multiply(fg.getPrixM3()).setScale(2, RoundingMode.HALF_UP);
        res.setPartVariable(partVar);

        // Taxe individuelle appliquée au locataire : montantTotal - partVariable
        BigDecimal taxeLoc = entity.getMontantTotal().subtract(partVar).setScale(2, RoundingMode.HALF_UP);
        res.setMontantFixe(taxeLoc);

        res.setAncienIndex(releve.getAncienIndex());
        res.setNouvelIndex(releve.getNouvelIndex());
        res.setConsommation(releve.getConsommation());

        // Restituer le locataire historique de cette facture
        if (entity.getNomLocataire() != null && !entity.getNomLocataire().isBlank()) {
            res.setIdLocataire(entity.getLocataire() != null ? entity.getLocataire().getIdLocataire() : null);
            res.setNomLocataire(entity.getNomLocataire());
            res.setPrenomLocataire(entity.getPrenomLocataire());
            res.setContactLocataire(entity.getContactLocataire());
        } else if (entity.getLocataire() != null) {
            res.setIdLocataire(entity.getLocataire().getIdLocataire());
            res.setNomLocataire(entity.getLocataire().getNom());
            res.setPrenomLocataire(entity.getLocataire().getPrenom());
            res.setContactLocataire(entity.getContactLocataire());
        } else {
            // Rétrocompatibilité : rechercher l'occupant effectif de la période de facturation
            Optional<Locataire> locOpt = occuperService.getLocatairePourPeriode(appt.getIdAppartement(), fg.getMois(), fg.getAnnee());
            locOpt.ifPresent(loc -> {
                res.setIdLocataire(loc.getIdLocataire());
                res.setNomLocataire(loc.getNom());
                res.setPrenomLocataire(loc.getPrenom());
                res.setContactLocataire(loc.getContact());
                // Figer pour les prochains affichages
                entity.setLocataire(loc);
                entity.setNomLocataire(loc.getNom());
                entity.setPrenomLocataire(loc.getPrenom());
                entity.setContactLocataire(loc.getContact());
                factureLocRepository.save(entity);
            });
        }

        return res;
    }
}
