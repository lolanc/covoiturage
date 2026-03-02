package com.covoiturage.backend.Utilisateur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;
import com.covoiturage.backend.utilisateur.service.UtilisateurService;

@ExtendWith(MockitoExtension.class)
class UtilisateurServiceTest {

        @Mock
        private UtilisateurRepository utilisateurRepositoryMock;

        @InjectMocks
        private UtilisateurService utilisateurService;

        /**
         * Vérifie que le service retourne un utilisateur existant sans effectuer de
         * sauvegarde.
         */
        @Test
        void testRechercherOuCreerUtilisateur_UtilisateurExistant() {
                when(utilisateurRepositoryMock.findByPrenomAndNom("Olivier", "Desjardins"))
                                .thenReturn(new Utilisateur("Olivier", "Desjardins", "olivier.desjardins@gmail.com"));

                Utilisateur utilisateur = utilisateurService.rechercherOuCreerUtilisateur("Olivier", "Desjardins");

                assertEquals("Olivier", utilisateur.getPrenom());
                assertEquals("Desjardins", utilisateur.getNom());
                assertEquals("olivier.desjardins@gmail.com", utilisateur.getEmail());
                verify(utilisateurRepositoryMock, never()).save(any());
        }

        /**
         * Vérifie que le service crée et sauvegarde un utilisateur lorsque celui-ci
         * n'existe pas encore.
         */
        @Test
        void testRechercherOuCreerUtilisateur_UtilisateurInexistant() {
                when(utilisateurRepositoryMock.findByPrenomAndNom("Marie", "Dubois"))
                                .thenReturn(null);

                Utilisateur utilisateur = utilisateurService.rechercherOuCreerUtilisateur("Marie", "Dubois");

                assertEquals("Marie", utilisateur.getPrenom());
                verify(utilisateurRepositoryMock)
                                .save(argThat(utilisateurSauvegarde -> (utilisateurSauvegarde.getPrenom())
                                                .equals("Marie") &&
                                                (utilisateurSauvegarde.getNom()).equals("Dubois") &&
                                                (utilisateurSauvegarde.getEmail()).equals("marie.dubois@gmail.com")));
        }
}
