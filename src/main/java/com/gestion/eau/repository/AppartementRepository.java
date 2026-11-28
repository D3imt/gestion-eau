package com.gestion.eau.repository;

import com.gestion.eau.entity.Appartement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AppartementRepository extends JpaRepository<Appartement, Integer> {
    Optional<Appartement> findByNumero(String numero);
    boolean existsByNumero(String numero);
}
