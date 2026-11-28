package com.gestion.eau.repository;

import com.gestion.eau.entity.Occuper;
import com.gestion.eau.entity.OccuperId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface OccuperRepository extends JpaRepository<Occuper, OccuperId> {

    List<Occuper> findByAppartement_IdAppartement(Integer idAppartement);

    List<Occuper> findByLocataire_IdLocataire(Integer idLocataire);

    @Query("SELECT o FROM Occuper o WHERE o.appartement.idAppartement = :idAppartement " +
           "AND o.id.dateDebut <= :date " +
           "AND (o.dateFin IS NULL OR o.dateFin >= :date) " +
           "ORDER BY o.id.dateDebut DESC")
    List<Occuper> findActiveOccupationsAtDate(@Param("idAppartement") Integer idAppartement,
                                             @Param("date") LocalDate date);

    @Query("SELECT o FROM Occuper o WHERE o.appartement.idAppartement = :idAppartement " +
           "AND o.id.dateDebut <= :finMois " +
           "AND (o.dateFin IS NULL OR o.dateFin >= :debutMois) " +
           "ORDER BY o.id.dateDebut DESC")
    List<Occuper> findOccupationsForMonth(@Param("idAppartement") Integer idAppartement,
                                         @Param("debutMois") LocalDate debutMois,
                                         @Param("finMois") LocalDate finMois);

    @Query("SELECT COUNT(DISTINCT o.appartement.idAppartement) FROM Occuper o " +
           "WHERE o.id.dateDebut <= :finMois " +
           "AND (o.dateFin IS NULL OR o.dateFin >= :debutMois)")
    long countOccupiedAppartementsForMonth(@Param("debutMois") LocalDate debutMois,
                                          @Param("finMois") LocalDate finMois);

    @Query("SELECT COUNT(DISTINCT o.appartement.idAppartement) FROM Occuper o " +
           "WHERE o.id.dateDebut <= :now " +
           "AND (o.dateFin IS NULL OR o.dateFin >= :now)")
    long countActiveOccupiedAppartementsNow(@Param("now") LocalDate now);

    default Optional<Occuper> findActiveOccupation(Integer idAppartement, LocalDate date) {
        List<Occuper> list = findActiveOccupationsAtDate(idAppartement, date);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
