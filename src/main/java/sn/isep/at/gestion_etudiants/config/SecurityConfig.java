package sn.isep.at.gestion_etudiants.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. On désactive le CSRF pour pouvoir faire des requêtes POST/PUT/DELETE facilement sur nos API
                .csrf(csrf -> csrf.disable())

                // 2. On configure les autorisations d'accès aux URLs
                .authorizeHttpRequests(auth -> auth
                        // On autorise TOUT LE MONDE à accéder aux URL de Swagger et de la doc OpenAPI
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        // Toutes les autres requêtes (comme tes API /etudiants) nécessitent une connexion
                        .anyRequest().authenticated()
                )

                // 3. On garde l'authentification de base (Popup ou formulaire) pour le reste
                .httpBasic(org.springframework.security.config.Customizer.withDefaults());

        return http.build();
    }
}