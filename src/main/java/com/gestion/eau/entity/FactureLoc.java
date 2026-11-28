package com.gestion.eau.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "Facture_Loc")
public class FactureLoc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idFacture_loc")
    private Integer idFactureLoc;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idReleve", nullable = false, unique = true)
    private ReleveIndex releveIndex;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idLocataire")
    private Locataire locataire;

    @Column(name = "nom_locataire", length = 100)
    private String nomLocataire;

    @Column(name = "prenom_locataire", length = 100)
    private String prenomLocataire;

    @Column(name = "contact_locataire", length = 50)
    private String contactLocataire;

    @Column(name = "libelle", nullable = false, length = 100)
    private String libelle;

    @Column(name = "montant_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal montantTotal;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", columnDefinition = "ENUM('generee', 'archivee') DEFAULT 'generee'")
    private FactureStatut statut = FactureStatut.generee;

    @Column(name = "date_generation", nullable = false)
    private LocalDate dateGeneration;

    public FactureLoc() {
    }

    public FactureLoc(Integer idFactureLoc, ReleveIndex releveIndex, String libelle,
                      BigDecimal montantTotal, FactureStatut statut, LocalDate dateGeneration) {
        this.idFactureLoc = idFactureLoc;
        this.releveIndex = releveIndex;
        this.libelle = libelle;
        this.montantTotal = montantTotal;
        this.statut = statut;
        this.dateGeneration = dateGeneration;
    }

    public Locataire getLocataire() {
        return locataire;
    }

    public void setLocataire(Locataire locataire) {
        this.locataire = locataire;
    }

    public String getNomLocataire() {
        return nomLocataire;
    }

    public void setNomLocataire(String nomLocataire) {
        this.nomLocataire = nomLocataire;
    }

    public String getPrenomLocataire() {
        return prenomLocataire;
    }

    public void setPrenomLocataire(String prenomLocataire) {
        this.prenomLocataire = prenomLocataire;
    }

    public String getContactLocataire() {
        return contactLocataire;
    }

    public void setContactLocataire(String contactLocataire) {
        this.contactLocataire = contactLocataire;
    }

    public Integer getIdFactureLoc() {
        return idFactureLoc;
    }

    public void setIdFactureLoc(Integer idFactureLoc) {
        this.idFactureLoc = idFactureLoc;
    }

    public ReleveIndex getReleveIndex() {
        return releveIndex;
    }

    public void setReleveIndex(ReleveIndex releveIndex) {
        this.releveIndex = releveIndex;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public BigDecimal getMontantTotal() {
        return montantTotal;
    }

    public void setMontantTotal(BigDecimal montantTotal) {
        this.montantTotal = montantTotal;
    }

    public FactureStatut getStatut() {
        return statut;
    }

    public void setStatut(FactureStatut statut) {
        this.statut = statut;
    }

    public LocalDate getDateGeneration() {
        return dateGeneration;
    }

    public void setDateGeneration(LocalDate dateGeneration) {
        this.dateGeneration = dateGeneration;
    }
}
