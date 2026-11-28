package com.gestion.eau.repository;

import com.gestion.eau.entity.FactureGlobale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FactureGlobaleRepository extends JpaRepository<FactureGlobale, Integer> {
    Optional<FactureGlobale> findByMoisAndAnnee(Integer mois, Integer annee);
    boolean existsByMoisAndAnnee(Integer mois, Integer annee);
    List<FactureGlobale> findAllByOrderByAnneeDescMoisDesc();
}
