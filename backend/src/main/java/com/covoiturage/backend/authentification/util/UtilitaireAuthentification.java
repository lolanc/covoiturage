package com.covoiturage.backend.authentification.util;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

public final class UtilitaireAuthentification {

    private UtilitaireAuthentification() {
    }

    public static String extraireCourrielAuthentifie(Principal principal) {
        if (principal != null && principal.getName() != null
            && !principal.getName().isBlank()) {
            return principal.getName();
        }

        Authentication authentication = SecurityContextHolder
            .getContext()
            .getAuthentication();

        if (authentication == null || authentication.getName() == null) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Utilisateur non authentifie");
        }

        String courriel = authentication.getName();
        if (courriel.isBlank() || "anonymousUser".equals(courriel)) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Utilisateur non authentifie");
        }

        return courriel;
    }
}
