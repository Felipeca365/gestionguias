package com.transportistas.gestionguias.security;

import java.util.Collection;
import java.util.List;
import java.util.Locale;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private static final String ROLE_CLAIM =
            "extension_consultaRole";

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Solo el usuario de descarga puede descargar guías
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/guias/*/descargar"
                        )
                        .hasAuthority("ROLE_DESCARGA_GUIAS")

                        // El operador administra el resto de endpoints de guías
                        .requestMatchers("/api/guias/**")
                        .hasAuthority("ROLE_OPERADOR_GUIAS")

                        // El operador procesa manualmente la cola principal
                        .requestMatchers("/api/colas/**")
                        .hasAuthority("ROLE_OPERADOR_GUIAS")

                        // Cualquier otra ruta requiere token válido
                        .anyRequest()
                        .authenticated()
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()
                                )
                        )
                );

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter
            jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                this::extractAuthorities
        );

        return converter;
    }

    private Collection<GrantedAuthority> extractAuthorities(
            Jwt jwt) {

        Object claim = jwt.getClaim(ROLE_CLAIM);

        if (!(claim instanceof String role)
                || role.isBlank()) {

            return List.of();
        }

        String roleNormalizado =
                role.trim().toUpperCase(Locale.ROOT);

        /*
         * Compatibilidad con los roles anteriores:
         * profesor = operador del sistema
         * consulta = usuario que solo descarga
         */
        roleNormalizado = switch (roleNormalizado) {
            case "PROFESOR" -> "OPERADOR_GUIAS";
            case "CONSULTA" -> "DESCARGA_GUIAS";
            default -> roleNormalizado;
        };

        return List.of(
                new SimpleGrantedAuthority(
                        "ROLE_" + roleNormalizado
                )
        );
    }
}