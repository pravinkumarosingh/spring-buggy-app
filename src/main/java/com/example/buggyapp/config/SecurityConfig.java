package com.example.buggyapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // BUG (#18): CSRF protection disabled globally with no justification/comment
            // and no compensating controls. Fine for a pure stateless JWT API, but this
            // app also exposes session-based endpoints, making it vulnerable to
            // cross-site request forgery.
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // BUG (#18 continued): permitAll() on every request, including
                // /actuator/** (see application.properties bug) and employee CRUD
                // endpoints that should require authentication/roles.
                .anyRequest().permitAll()
            )
            .cors(cors -> cors.configurationSource(corsConfigurationSource()));
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // BUG (#18 continued): Wildcard origin combined with allowCredentials(true).
        // Browsers reject this combination for good reason (it would let ANY website
        // make authenticated, credentialed requests on a user's behalf) - it is both a
        // security bug and, if it were technically permitted, a live CSRF/CORS
        // vulnerability.
        configuration.setAllowedOrigins(List.of("*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // BUG (#19): NoOpPasswordEncoder stores/compares passwords in PLAIN TEXT.
        // Should be BCryptPasswordEncoder (or Argon2/SCrypt). Any DB leak directly
        // exposes every user's real password.
        return NoOpPasswordEncoder.getInstance();
    }
}
