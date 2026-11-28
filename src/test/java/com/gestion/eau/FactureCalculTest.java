package com.gestion.eau;

import com.gestion.eau.dto.FactureGlobaleRequest;
import com.gestion.eau.dto.FactureGlobaleResponse;
import com.gestion.eau.dto.ReleveIndexRequest;
import com.gestion.eau.dto.ReleveIndexResponse;
import com.gestion.eau.dto.FactureLocResponse;
import com.gestion.eau.entity.Appartement;
import com.gestion.eau.exception.BusinessException;
import com.gestion.eau.repository.AppartementRepository;
import com.gestion.eau.service.FactureService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
@Transactional
class FactureCalculTest {

    @Autowired
    private FactureService factureService;

    @Autowired
    private AppartementRepository appartementRepository;

    @Autowired
    private com.gestion.eau.repository.LocataireRepository locataireRepository;

    @Autowired
    private com.gestion.eau.repository.OccuperRepository occuperRepository;

    @Autowired
    private com.gestion.eau.service.LocataireService locataireService;

    @Autowired
    private com.gestion.eau.service.AppartementService appartementService;

    @Autowired
    private com.gestion.eau.repository.ReleveIndexRepository releveIndexRepository;

    @Autowired
    private com.gestion.eau.service.OccuperService occuperService;

    private Appartement appartement;

    @BeforeEach
    void setUp() {
        appartement = appartementRepository.save(new Appartement(null, "T101", "Appartement de test"));
    }

    @Test
    @DisplayName("Test Contexte Métier 1 à 4 : Calcul précis de la consommation et de la facture individuelle avec nouvelle formule taxe")
    void testCalculConsommationEtFacture() {
        // 1. Facture Globale : Prix du m³ = 3.50, Montant Fixe Total = 15.00
        FactureGlobaleRequest fgReq = new FactureGlobaleRequest(
                10,
                2026,
                new BigDecimal("3.50"),
                new BigDecimal("15.00")
        );
        FactureGlobaleResponse fg = factureService.creerFactureGlobale(fgReq);
        assertNotNull(fg.getIdFacGlobale());

        // 2. Saisie des index : Ancien = 120.00 m³, Nouvel = 145.50 m³
        ReleveIndexRequest rReq = new ReleveIndexRequest(
                appartement.getIdAppartement(),
                fg.getIdFacGlobale(),
                new BigDecimal("120.00"),
                new BigDecimal("145.50")
        );

        // 3. Calcul automatique de la consommation : 145.50 - 120.00 = 25.50 m³
        ReleveIndexResponse releve = factureService.enregistrerReleve(rReq, true);
        assertEquals(new BigDecimal("25.50"), releve.getConsommation());
        assertTrue(releve.isFactureGeneree());

        // 4. Formule de calcul :
        // taxe_loc = taxe_totale / (nbre_apparts_occupes + 1)
        // Total = (Consommation × Prix m³) + taxe_loc
        long nbreOccupes = occuperService.countAppartementsOccupes(fgReq.getMois(), fgReq.getAnnee());
        BigDecimal diviseur = BigDecimal.valueOf(nbreOccupes + 1);
        BigDecimal taxeLoc = fgReq.getMontantlocCompteurTva().divide(diviseur, 2, RoundingMode.HALF_UP);
        BigDecimal attenduPartVariable = releve.getConsommation().multiply(fgReq.getPrixM3()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal attenduTotal = attenduPartVariable.add(taxeLoc).setScale(2, RoundingMode.HALF_UP);

        FactureLocResponse factureLoc = factureService.getFactureLocataireById(releve.getIdFactureLoc());
        assertNotNull(factureLoc);
        assertEquals(attenduTotal, factureLoc.getMontantTotal());
        assertEquals(taxeLoc, factureLoc.getMontantFixe());
        assertEquals("Facture d'eau Octobre 2026 - Appartement T101", factureLoc.getLibelle());
        assertEquals("EUR", factureLoc.getDevise());
        assertEquals("€", factureLoc.getDeviseSymbole());
        assertEquals("Octobre", factureLoc.getMoisNom());
    }

    @Test
    @DisplayName("Test Multi-Devises : Facture en FCFA avec formule taxe_loc")
    void testCalculFactureFcfa() {
        // Facture en FCFA : Prix m³ = 650, Fixe = 2500
        FactureGlobaleRequest fgReq = new FactureGlobaleRequest(
                3, // Mars
                2026,
                new BigDecimal("650.00"),
                new BigDecimal("2500.00"),
                "FCFA"
        );
        FactureGlobaleResponse fg = factureService.creerFactureGlobale(fgReq);
        assertEquals("FCFA", fg.getDevise());
        assertEquals("FCFA", fg.getDeviseSymbole());
        assertEquals("Mars", fg.getMoisNom());

        ReleveIndexRequest rReq = new ReleveIndexRequest(
                appartement.getIdAppartement(),
                fg.getIdFacGlobale(),
                new BigDecimal("50.00"),
                new BigDecimal("60.00") // Conso = 10 m³
        );
        ReleveIndexResponse releve = factureService.enregistrerReleve(rReq, true);
        assertEquals(new BigDecimal("10.00"), releve.getConsommation());
        assertEquals("FCFA", releve.getDevise());
        assertEquals("FCFA", releve.getDeviseSymbole());

        long nbreOccupes = occuperService.countAppartementsOccupes(fgReq.getMois(), fgReq.getAnnee());
        BigDecimal diviseur = BigDecimal.valueOf(nbreOccupes + 1);
        BigDecimal taxeLoc = fgReq.getMontantlocCompteurTva().divide(diviseur, 2, RoundingMode.HALF_UP);
        BigDecimal attenduPartVariable = releve.getConsommation().multiply(fgReq.getPrixM3()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal attenduTotal = attenduPartVariable.add(taxeLoc).setScale(2, RoundingMode.HALF_UP);

        FactureLocResponse factureLoc = factureService.getFactureLocataireById(releve.getIdFactureLoc());
        assertEquals(attenduTotal, factureLoc.getMontantTotal());
        assertEquals(taxeLoc, factureLoc.getMontantFixe());
        assertEquals("FCFA", factureLoc.getDevise());
        assertEquals("Facture d'eau Mars 2026 - Appartement T101", factureLoc.getLibelle());
    }

    @Test
    @DisplayName("Règle Métier : Impossibilité d'assigner deux fois le même appartement occupé")
    void testDoubleAssignationInterdite() {
        com.gestion.eau.entity.Locataire loc1 = locataireRepository.save(new com.gestion.eau.entity.Locataire(null, "Martin", "Pierre", "0611223344"));
        com.gestion.eau.entity.Locataire loc2 = locataireRepository.save(new com.gestion.eau.entity.Locataire(null, "Bernard", "Sophie", "0622334455"));

        // Première assignation
        com.gestion.eau.dto.OccuperRequest req1 = new com.gestion.eau.dto.OccuperRequest(
                appartement.getIdAppartement(), loc1.getIdLocataire(), java.time.LocalDate.of(2026, 1, 1), null);
        assertDoesNotThrow(() -> occuperService.assignerLocataire(req1));

        // Deuxième assignation sur le même appartement déjà occupé -> doit échouer
        com.gestion.eau.dto.OccuperRequest req2 = new com.gestion.eau.dto.OccuperRequest(
                appartement.getIdAppartement(), loc2.getIdLocataire(), java.time.LocalDate.of(2026, 2, 1), null);
        assertThrows(BusinessException.class, () -> occuperService.assignerLocataire(req2));
    }

    @Test
    @DisplayName("Règle Métier : Le nom du locataire apparaît bien sur la facture")
    void testNomLocataireSurFacture() {
        com.gestion.eau.entity.Locataire loc = locataireRepository.save(new com.gestion.eau.entity.Locataire(null, "Dubois", "Marie", "0699887766"));
        com.gestion.eau.dto.OccuperRequest occReq = new com.gestion.eau.dto.OccuperRequest(
                appartement.getIdAppartement(), loc.getIdLocataire(), java.time.LocalDate.of(2026, 11, 15), null);
        occuperService.assignerLocataire(occReq);

        FactureGlobaleRequest fgReq = new FactureGlobaleRequest(11, 2026, new BigDecimal("4.00"), new BigDecimal("10.00"), "EUR");
        FactureGlobaleResponse fg = factureService.creerFactureGlobale(fgReq);

        ReleveIndexRequest rReq = new ReleveIndexRequest(appartement.getIdAppartement(), fg.getIdFacGlobale(), new BigDecimal("10.00"), new BigDecimal("25.00"));
        ReleveIndexResponse releve = factureService.enregistrerReleve(rReq, true);

        FactureLocResponse factureLoc = factureService.getFactureLocataireById(releve.getIdFactureLoc());
        assertNotNull(factureLoc.getNomLocataire());
        assertEquals("Dubois", factureLoc.getNomLocataire());
        assertEquals("Marie", factureLoc.getPrenomLocataire());
    }

    @Test
    @DisplayName("Validation Métier : Le nouvel index ne peut pas être inférieur à l'ancien index")
    void testIndexInvalide() {
        FactureGlobaleRequest fgReq = new FactureGlobaleRequest(
                11,
                2026,
                new BigDecimal("4.00"),
                new BigDecimal("10.00")
        );
        FactureGlobaleResponse fg = factureService.creerFactureGlobale(fgReq);

        ReleveIndexRequest rReq = new ReleveIndexRequest(
                appartement.getIdAppartement(),
                fg.getIdFacGlobale(),
                new BigDecimal("150.00"),
                new BigDecimal("140.00") // Erreur : nouvel < ancien
        );

        assertThrows(BusinessException.class, () -> factureService.enregistrerReleve(rReq, true));
    }

    @Test
    @DisplayName("Test Suppression Locataire : Suppression fluide même avec des occupations associées")
    void testSuppressionLocataireAvecOccupation() {
        // 1. Créer un locataire
        com.gestion.eau.entity.Locataire loc = locataireRepository.save(
                new com.gestion.eau.entity.Locataire(null, "Durand", "Paul", "0700000000")
        );
        Integer idLoc = loc.getIdLocataire();

        // 2. Assigner une occupation à ce locataire
        com.gestion.eau.entity.OccuperId occId = new com.gestion.eau.entity.OccuperId(
                appartement.getIdAppartement(), idLoc, java.time.LocalDate.of(2026, 1, 1)
        );
        occuperRepository.save(new com.gestion.eau.entity.Occuper(occId, appartement, loc, null));

        // Vérifier que l'occupation existe
        assertFalse(occuperRepository.findByLocataire_IdLocataire(idLoc).isEmpty());

        // 3. Supprimer le locataire : doit réussir sans aucune exception de contrainte de clé étrangère
        assertDoesNotThrow(() -> locataireService.deleteLocataire(idLoc));

        // 4. Vérifier que le locataire et ses occupations sont bien supprimés
        assertTrue(locataireRepository.findById(idLoc).isEmpty());
        assertTrue(occuperRepository.findByLocataire_IdLocataire(idLoc).isEmpty());
    }

    @Test
    @DisplayName("Test Suppression Appartement : Suppression fluide même avec occupations, relevés et factures")
    void testSuppressionAppartementAvecHistorique() {
        // 1. Créer un appartement dédié
        Appartement appt = appartementRepository.save(new Appartement(null, "T999", "Appartement test suppression"));
        Integer apptId = appt.getIdAppartement();

        // 2. Facture globale
        FactureGlobaleRequest fgReq = new FactureGlobaleRequest(5, 2026, new BigDecimal("3.00"), new BigDecimal("10.00"), "EUR");
        FactureGlobaleResponse fg = factureService.creerFactureGlobale(fgReq);

        // 3. Relevé + Facture locataire
        ReleveIndexRequest rReq = new ReleveIndexRequest(apptId, fg.getIdFacGlobale(), new BigDecimal("10.00"), new BigDecimal("20.00"));
        ReleveIndexResponse releve = factureService.enregistrerReleve(rReq, true);
        assertNotNull(releve.getIdFactureLoc());

        // 4. Suppression sans difficulté
        assertDoesNotThrow(() -> appartementService.deleteAppartement(apptId));

        // 5. Vérifier que l'appartement et ses relevés sont bien supprimés
        assertTrue(appartementRepository.findById(apptId).isEmpty());
        assertTrue(releveIndexRepository.findByAppartement_IdAppartement(apptId).isEmpty());
    }

    @Test
    @DisplayName("Règle Métier : Succession de locataires et fidélité de l'historique de facturation")
    void testSuccessionLocatairesSurMemeAppartementEtSuppression() {
        // 1. Locataire 1 ("Ancien", "Jean") pour Septembre 2026 (01/09/2026 au 30/09/2026)
        com.gestion.eau.entity.Locataire loc1 = locataireRepository.save(
                new com.gestion.eau.entity.Locataire(null, "Ancien", "Jean", "0601010101"));
        com.gestion.eau.dto.OccuperRequest occ1 = new com.gestion.eau.dto.OccuperRequest(
                appartement.getIdAppartement(), loc1.getIdLocataire(),
                java.time.LocalDate.of(2026, 9, 1), java.time.LocalDate.of(2026, 9, 30));
        occuperService.assignerLocataire(occ1);

        // 2. Facture de Septembre 2026
        FactureGlobaleRequest fgReqSep = new FactureGlobaleRequest(9, 2026, new BigDecimal("3.00"), new BigDecimal("10.00"), "EUR");
        FactureGlobaleResponse fgSep = factureService.creerFactureGlobale(fgReqSep);
        ReleveIndexRequest rReqSep = new ReleveIndexRequest(appartement.getIdAppartement(), fgSep.getIdFacGlobale(), new BigDecimal("0.00"), new BigDecimal("10.00"));
        ReleveIndexResponse relSep = factureService.enregistrerReleve(rReqSep, true);

        // Vérifier que la facture de Septembre est attribuée à "Ancien Jean"
        FactureLocResponse facSep = factureService.getFactureLocataireById(relSep.getIdFactureLoc());
        assertEquals("Ancien", facSep.getNomLocataire());
        assertEquals("Jean", facSep.getPrenomLocataire());

        // 3. Nouveau locataire 2 ("Nouveau", "Paul") qui emménage en Octobre (01/10/2026)
        com.gestion.eau.entity.Locataire loc2 = locataireRepository.save(
                new com.gestion.eau.entity.Locataire(null, "Nouveau", "Paul", "0602020202"));
        com.gestion.eau.dto.OccuperRequest occ2 = new com.gestion.eau.dto.OccuperRequest(
                appartement.getIdAppartement(), loc2.getIdLocataire(),
                java.time.LocalDate.of(2026, 10, 1), null);
        occuperService.assignerLocataire(occ2);

        // 4. Facture d'Octobre 2026
        FactureGlobaleRequest fgReqOct = new FactureGlobaleRequest(10, 2026, new BigDecimal("3.00"), new BigDecimal("10.00"), "EUR");
        FactureGlobaleResponse fgOct = factureService.creerFactureGlobale(fgReqOct);
        ReleveIndexRequest rReqOct = new ReleveIndexRequest(appartement.getIdAppartement(), fgOct.getIdFacGlobale(), new BigDecimal("10.00"), new BigDecimal("25.00"));
        ReleveIndexResponse relOct = factureService.enregistrerReleve(rReqOct, true);

        // La facture d'Octobre doit appartenir à "Nouveau Paul"
        FactureLocResponse facOct = factureService.getFactureLocataireById(relOct.getIdFactureLoc());
        assertEquals("Nouveau", facOct.getNomLocataire());
        assertEquals("Paul", facOct.getPrenomLocataire());

        // LA FACTURE DE SEPTEMBRE DOIT TOUJOURS APPARTENIR À "Ancien Jean", ET JAMAIS AU NOUVEAU !
        FactureLocResponse facSepRevue = factureService.getFactureLocataireById(relSep.getIdFactureLoc());
        assertEquals("Ancien", facSepRevue.getNomLocataire());
        assertEquals("Jean", facSepRevue.getPrenomLocataire());

        // 5. Même si l'on supprime l'ancien locataire du répertoire actif :
        locataireService.deleteLocataire(loc1.getIdLocataire());
        assertTrue(locataireRepository.findById(loc1.getIdLocataire()).isEmpty());

        // L'historique de la facture de Septembre CONSERVE son nom et ne saute jamais sur le nouveau !
        FactureLocResponse facSepApresSuppression = factureService.getFactureLocataireById(relSep.getIdFactureLoc());
        assertEquals("Ancien", facSepApresSuppression.getNomLocataire());
        assertEquals("Jean", facSepApresSuppression.getPrenomLocataire());
    }
}
