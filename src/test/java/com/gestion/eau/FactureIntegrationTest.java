package com.gestion.eau;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gestion.eau.dto.AuthRequest;
import com.gestion.eau.dto.FactureGlobaleRequest;
import com.gestion.eau.dto.ReleveIndexRequest;
import com.gestion.eau.entity.Appartement;
import com.gestion.eau.entity.Locataire;
import com.gestion.eau.entity.Occuper;
import com.gestion.eau.entity.OccuperId;
import com.gestion.eau.entity.User;
import com.gestion.eau.repository.AppartementRepository;
import com.gestion.eau.repository.LocataireRepository;
import com.gestion.eau.repository.OccuperRepository;
import com.gestion.eau.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
class FactureIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AppartementRepository appartementRepository;

    @Autowired
    private LocataireRepository locataireRepository;

    @Autowired
    private OccuperRepository occuperRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String jwtToken;
    private Appartement appartement;

    @BeforeEach
    void setUp() throws Exception {
        userRepository.deleteAll();
        occuperRepository.deleteAll();
        locataireRepository.deleteAll();
        appartementRepository.deleteAll();

        // Créer utilisateur admin
        User admin = new User(null, "admin", passwordEncoder.encode("admin123"));
        userRepository.save(admin);

        // Connexion pour récupérer le token JWT
        AuthRequest authReq = new AuthRequest("admin", "admin123");
        MvcResult authResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authReq)))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = authResult.getResponse().getContentAsString();
        this.jwtToken = objectMapper.readTree(responseBody).get("token").asText();

        // Données locatives
        appartement = appartementRepository.save(new Appartement(null, "A101", "2 pièces"));
        Locataire locataire = locataireRepository.save(new Locataire(null, "Dupont", "Jean", "0601020304"));
        occuperRepository.save(new Occuper(
                new OccuperId(appartement.getIdAppartement(), locataire.getIdLocataire(), LocalDate.of(2026, 1, 1)),
                appartement, locataire, null));
    }

    @Test
    @DisplayName("Cycle complet : Login -> Création facture globale -> Saisie index -> Calcul facture locataire -> Téléchargement PDF")
    void testCycleCompletFacturationEtPdf() throws Exception {
        // 1. Enregistrer une facture globale (Mois = 10, Année = 2026, Prix m³ = 4.00, Frais Fixes = 12.50)
        FactureGlobaleRequest fgReq = new FactureGlobaleRequest(10, 2026, new BigDecimal("4.00"), new BigDecimal("12.50"));
        MvcResult fgResult = mockMvc.perform(post("/api/factures-globales")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(fgReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idFacGlobale").exists())
                .andReturn();

        Integer idFacGlobale = objectMapper.readTree(fgResult.getResponse().getContentAsString())
                .get("idFacGlobale").asInt();

        // 2. Saisie des index : Ancien = 100, Nouvel = 120 -> Consommation = 20 m³
        ReleveIndexRequest releveReq = new ReleveIndexRequest(
                appartement.getIdAppartement(),
                idFacGlobale,
                new BigDecimal("100.00"),
                new BigDecimal("120.00")
        );

        MvcResult releveResult = mockMvc.perform(post("/api/releves?autoGenererFacture=true")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(releveReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.consommation").value(20.00))
                .andExpect(jsonPath("$.factureGeneree").value(true))
                .andReturn();

        Integer idFactureLoc = objectMapper.readTree(releveResult.getResponse().getContentAsString())
                .get("idFactureLoc").asInt();

        // 3. Vérifier le calcul avec la formule taxe_loc = taxe_totale / (nbre_apparts + 1)
        // nbre_apparts = 1 -> diviseur = 2 -> taxe_loc = 12.50 / 2 = 6.25
        // Total = (20 * 4.00) + 6.25 = 80.00 + 6.25 = 86.25
        mockMvc.perform(get("/api/factures-locataires/" + idFactureLoc)
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montantTotal").value(86.25))
                .andExpect(jsonPath("$.montantFixe").value(6.25))
                .andExpect(jsonPath("$.nomLocataire").value("Dupont"))
                .andExpect(jsonPath("$.statut").value("generee"));

        // 4. Téléchargement du PDF généré par iText 7
        MvcResult pdfResult = mockMvc.perform(get("/api/factures-locataires/" + idFactureLoc + "/pdf")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().exists("Content-Disposition"))
                .andReturn();

        byte[] pdfContent = pdfResult.getResponse().getContentAsByteArray();
        org.junit.jupiter.api.Assertions.assertTrue(pdfContent.length > 0);
        org.junit.jupiter.api.Assertions.assertEquals("%PDF-", new String(pdfContent, 0, 5));
    }
}
