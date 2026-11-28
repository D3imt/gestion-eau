package com.gestion.eau.config;

import com.gestion.eau.entity.Appartement;
import com.gestion.eau.entity.Locataire;
import com.gestion.eau.entity.Occuper;
import com.gestion.eau.entity.OccuperId;
import com.gestion.eau.entity.User;
import com.gestion.eau.repository.AppartementRepository;
import com.gestion.eau.repository.LocataireRepository;
import com.gestion.eau.repository.OccuperRepository;
import com.gestion.eau.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final AppartementRepository appartementRepository;
    private final LocataireRepository locataireRepository;
    private final OccuperRepository occuperRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           AppartementRepository appartementRepository,
                           LocataireRepository locataireRepository,
                           OccuperRepository occuperRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.appartementRepository = appartementRepository;
        this.locataireRepository = locataireRepository;
        this.occuperRepository = occuperRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // 1. S'assurer que le compte administrateur propriétaire par défaut existe toujours
        if (!userRepository.existsByNom("admin")) {
            User admin = new User();
            admin.setNom("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            userRepository.save(admin);
            logger.info("=== Compte propriétaire initialisé avec succès : identifiant='admin', mot de passe='admin123' ===");
        }

        // 2. Initialiser des données de démonstration si la base est neuve
        if (appartementRepository.count() == 0 && locataireRepository.count() == 0) {
            logger.info("Initialisation de quelques données de démonstration...");

            Appartement a1 = appartementRepository.save(new Appartement(null, "A101", "Appartement 2 pièces - 1er étage"));
            Appartement a2 = appartementRepository.save(new Appartement(null, "A102", "Studio - 1er étage"));
            Appartement a3 = appartementRepository.save(new Appartement(null, "B201", "Appartement 3 pièces - 2ème étage"));

            Locataire l1 = locataireRepository.save(new Locataire(null, "Dupont", "Jean", "0601020304"));
            Locataire l2 = locataireRepository.save(new Locataire(null, "Martin", "Sophie", "0611223344"));
            Locataire l3 = locataireRepository.save(new Locataire(null, "Bernard", "Thomas", "0655667788"));

            occuperRepository.save(new Occuper(new OccuperId(a1.getIdAppartement(), l1.getIdLocataire(), LocalDate.of(2025, 1, 1)), a1, l1, null));
            occuperRepository.save(new Occuper(new OccuperId(a2.getIdAppartement(), l2.getIdLocataire(), LocalDate.of(2025, 2, 1)), a2, l2, null));
            occuperRepository.save(new Occuper(new OccuperId(a3.getIdAppartement(), l3.getIdLocataire(), LocalDate.of(2025, 3, 1)), a3, l3, null));

            logger.info("=== Données de démonstration créées : 3 appartements, 3 locataires, 3 occupations ===");
        }
    }
}
