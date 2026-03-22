package com.covoiturage.backend.authentification.filtre;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.covoiturage.backend.authentification.service.JwtService;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@org.springframework.context.annotation.Profile("!test")
// @Component
public class AuthentificationFiltre extends OncePerRequestFilter {

    public static final String SESSION_COOKIE_NAME = "auth_token";
    public static final String AUTH_LOGOUT_PATH = "/api/auth/deconnexion";

    private final JwtService jwtService;
    private final List<String> allowedOrigins;

    public AuthentificationFiltre(JwtService jwtService,
        @org.springframework.beans.factory.annotation.Value("${cors.allowed-origins:http://localhost:4200}")
        String allowedOriginsStr) {
        this.jwtService = jwtService;
        this.allowedOrigins = Arrays.stream(allowedOriginsStr.split(","))
            .map(String::trim)
            .filter(origin -> !origin.isEmpty())
            .collect(Collectors.toList());
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest requete) {
        String path = requete.getRequestURI();
        String methode = requete.getMethod();
        boolean estListePubliqueAnnonces = HttpMethod.GET.matches(methode)
            && ("/api/annonces".equals(path) || "/api/annonces/".equals(path));

        return path.startsWith("/api/auth/connexion")
            || path.startsWith("/api/auth/inscrire")
            || path.startsWith("/api/annonces/recherche")
            || estListePubliqueAnnonces;

    }

    @Override
    protected void doFilterInternal(
        @NonNull
        HttpServletRequest requete,
        @NonNull
        HttpServletResponse reponse,
        @NonNull
        FilterChain filterChain) throws ServletException, IOException {

        // Let OPTIONS (CORS preflight) pass through without auth
        if (requete.getMethod().equalsIgnoreCase(HttpMethod.OPTIONS.name())) {
            filterChain.doFilter(requete, reponse);
            return;
        }

        // Check that cookies exist at all
        Cookie[] cookies = requete.getCookies();
        if (cookies == null) {
            envoyerErreurAuth(requete, reponse);
            return;
        }

        // Find the auth cookie by name
        Optional<Cookie> authCookie = Arrays.stream(cookies)
            .filter(c -> c.getName() != null
                && c.getName().equals(SESSION_COOKIE_NAME))
            .findFirst();

        if (authCookie.isEmpty()) {
            envoyerErreurAuth(requete, reponse);
            return;
        }

        // Validate the JWT inside the cookie
        try {
            String token = authCookie.get().getValue();
            String courriel = jwtService.extraireCourriel(token);

            if (courriel == null || courriel.isBlank()) {
                envoyerErreurAuth(requete, reponse);
                return;
            }

            Authentication authCourante = SecurityContextHolder
                .getContext()
                .getAuthentication();
            boolean authAbsenteOuAnonyme = authCourante == null
                || !authCourante.isAuthenticated()
                || "anonymousUser".equals(authCourante.getName());

            if (authAbsenteOuAnonyme) {
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    courriel, null, List.of());
                authentication.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(requete));
                SecurityContextHolder.getContext()
                    .setAuthentication(authentication);
            }

        } catch (JwtException e) {
            envoyerErreurAuth(requete, reponse);
            return;
        }

        filterChain.doFilter(requete, reponse);
    }

    protected void envoyerErreurAuth(HttpServletRequest requete,
        HttpServletResponse reponse)
        throws IOException {

        // Clear the cookie on the client side
        Cookie cookieExpire = new Cookie(SESSION_COOKIE_NAME, null);
        cookieExpire.setPath("/");
        cookieExpire.setSecure(true);
        cookieExpire.setHttpOnly(true);
        cookieExpire.setMaxAge(0);
        reponse.addCookie(cookieExpire);

        // Maintain CORS headers so the frontend can read the error
        String origin = requete.getHeader(HttpHeaders.ORIGIN);
        if (origin != null && allowedOrigins.contains(origin)) {
            reponse.setHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, origin);
            reponse.setHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS,
                "true");
        }

        // Logout gets a 200 even if the session is already gone
        if (requete.getRequestURI().contains(AUTH_LOGOUT_PATH)) {
            reponse.setStatus(HttpServletResponse.SC_OK);
        } else {
            reponse.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }

}