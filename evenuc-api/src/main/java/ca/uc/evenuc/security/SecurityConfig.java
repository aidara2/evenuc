package ca.uc.evenuc.security;

import ca.uc.evenuc.dto.ErreurDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/** Quelles routes sont publiques, lesquelles demandent un jeton. */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // active @PreAuthorize sur les controleurs
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtService jwtService,
                                           ObjectMapper mapper) throws Exception {
        http
            // API REST sans session : pas besoin de protection CSRF
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth
                // Routes publiques (visiteur)
                .requestMatchers(HttpMethod.POST, "/api/auth/inscription", "/api/auth/connexion").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/categories", "/api/evenements", "/api/evenements/*").permitAll()
                .requestMatchers("/error").permitAll()
                // Tout le reste : il faut etre connecte (les roles sont verifies avec @PreAuthorize)
                .anyRequest().authenticated())

            .exceptionHandling(e -> e
                // Pas de jeton ou jeton invalide/expire : 401
                .authenticationEntryPoint((req, res, ex) -> ecrireErreur(res, mapper, 401,
                        "Authentification requise : jeton absent, invalide ou expiré"))
                // Connecte mais pas le bon role : 403
                .accessDeniedHandler((req, res, ex) -> ecrireErreur(res, mapper, 403,
                        "Accès refusé : votre rôle ne permet pas cette action")))

            // Notre filtre JWT passe avant le filtre standard de Spring
            .addFilterBefore(new JwtFilter(jwtService), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /** BCrypt pour hacher les mots de passe. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private void ecrireErreur(HttpServletResponse res, ObjectMapper mapper, int statut,
                              String message) throws IOException {
        res.setStatus(statut);
        res.setCharacterEncoding("UTF-8");
        res.setContentType("application/json");
        mapper.writeValue(res.getOutputStream(), new ErreurDto(statut, message));
    }
}
