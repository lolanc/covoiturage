package com.covoiturage.backend.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;

import com.covoiturage.backend.authentification.filtre.AuthentificationFiltre;
import com.covoiturage.backend.authentification.service.JwtService;

@Configuration
public class SecuriteConfiguration {

    @Bean
    @Profile("!test")
    public AuthentificationFiltre authentificationFiltre(
            JwtService jwtService,
            @org.springframework.beans.factory.annotation.Value("${cors.allowed-origins:http://localhost:4200}") String allowedOriginsStr) {
        return new AuthentificationFiltre(jwtService, allowedOriginsStr);
    }

    @Bean
    @Profile("!test")
    public SecurityFilterChain chaineDeFiltreSecurite(
            HttpSecurity http,
            AuthentificationFiltre authentificationFiltre) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(request -> {
                    var config = new CorsConfiguration();
                    config.setAllowedOrigins(List.of("http://localhost:4200"));
                    config.setAllowedMethods(List.of("*"));
                    config.setAllowedHeaders(List.of("*"));
                    config.setAllowCredentials(true);
                    return config;
                }))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/inscrire",
                                "/api/auth/connexion",
                                "/api/auth/deconnexion",
                                "/api/auth/recuperer-lien-reinitialisation",
                                "/api/auth/reinitialiser-mot-de-passe",
                                "/api/auth/verifier-token-reinitialisation")
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/auth/me").authenticated()
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/annonces",
                                "/api/annonces/recherche")
                        .permitAll()
                        .requestMatchers("/api/messageries/**").permitAll()
                        .requestMatchers("/api/reservations/**").permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(
                        authentificationFiltre,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder encoderMotDePasse() {
        return new BCryptPasswordEncoder();
    }
}