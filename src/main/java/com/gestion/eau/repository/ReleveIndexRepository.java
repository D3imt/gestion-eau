package com.gestion.eau.repository;

import com.gestion.eau.entity.ReleveIndex;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReleveIndexRepository extends JpaRepository<ReleveIndex, Integer> {

    List<ReleveIndex> findByFactureGlobale_IdFacGlobale(Integer idFacGlobale);

    List<ReleveIndex> findByAppartement_IdAppartement(Integer idAppartement);

    Optional<ReleveIndex> findByFactureGlobale_IdFacGlobaleAndAppartement_IdAppartement(
            Integer idFacGlobale, Integer idAppartement);

    @Query("SELECT r FROM ReleveIndex r " +
           "WHERE r.appartement.idAppartement = :idAppartement " +
           "ORDER BY r.factureGlobale.annee DESC, r.factureGlobale.mois DESC")
    List<ReleveIndex> findLatestByAppartement(@Param("idAppartement") Integer idAppartement);

    default Optional<ReleveIndex> findLatestReleveForAppartement(Integer idAppartement) {
        List<ReleveIndex> list = findLatestByAppartement(idAppartement);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
