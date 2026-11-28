package com.gestion.eau.repository;

import com.gestion.eau.entity.FactureLoc;
import com.gestion.eau.entity.FactureStatut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FactureLocRepository extends JpaRepository<FactureLoc, Integer> {

    Optional<FactureLoc> findByReleveIndex_IdReleve(Integer idReleve);

    boolean existsByReleveIndex_IdReleve(Integer idReleve);

    List<FactureLoc> findByLocataire_IdLocataire(Integer idLocataire);

    List<FactureLoc> findByReleveIndex_FactureGlobale_IdFacGlobale(Integer idFacGlobale);

    List<FactureLoc> findByStatut(FactureStatut statut);

    @Query("SELECT f FROM FactureLoc f " +
           "JOIN FETCH f.releveIndex r " +
           "JOIN FETCH r.appartement a " +
           "JOIN FETCH r.factureGlobale fg " +
           "WHERE f.idFactureLoc = :id")
    Optional<FactureLoc> findByIdWithDetails(@Param("id") Integer id);

    @Query("SELECT f FROM FactureLoc f " +
           "JOIN FETCH f.releveIndex r " +
           "JOIN FETCH r.appartement a " +
           "JOIN FETCH r.factureGlobale fg " +
           "ORDER BY fg.annee DESC, fg.mois DESC, a.numero ASC")
    List<FactureLoc> findAllWithDetails();
}
