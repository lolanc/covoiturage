package com.covoiturage.backend.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

@Component
@Profile("!test")
public class DataLoader implements ApplicationRunner {

    private static final String MOT_DE_PASSE_TEST = "test123";

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (utilisateurRepository.count() > 0) {
            return;
        }

        String motDePasseEncode = passwordEncoder.encode(MOT_DE_PASSE_TEST);

        utilisateurRepository.save(new Utilisateur(
            "Olivier", "Desjardins",
            "olivier@gmail.com", motDePasseEncode, "olivier"));

        utilisateurRepository.save(new Utilisateur(
            "Ramatoulaye", "Mbaye",
            "rama@gmail.com", motDePasseEncode, "rama"));

        utilisateurRepository.save(new Utilisateur(
            "Annie", "Nguyen",
            "annie.nguyen@hotmail.com", motDePasseEncode, "annie"));

        utilisateurRepository.save(new Utilisateur(
            "Marie", "Tremblay",
            "marie.tremblay@outlook.com", motDePasseEncode, "marie"));

        utilisateurRepository.save(new Utilisateur(
            "Pierre", "Gagnon",
            "pierre.gagnon@yahoo.com", motDePasseEncode, "pierre"));
    }
}
