package com.cozinhaconecta.infra;

import com.cozinhaconecta.handlers.CustomAuthenticationEntryPoint;
import com.cozinhaconecta.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserRepository userRepository;
    private final SecurityFilter securityFilter;

    @Bean
    @Primary
    public SecurityFilterChain configureHttp(HttpSecurity httpSecurity,
            CustomAuthenticationEntryPoint authenticationEntryPoint) throws Exception {
        return httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfig()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        // Pré-flight
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Auth
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/refresh-token").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/logout").permitAll()

                        // Registro
                        .requestMatchers(HttpMethod.POST, "/auth/admin-register").hasRole("OWNER")
                        .requestMatchers(HttpMethod.POST, "/auth/register").hasAnyRole("OWNER", "MANAGER")

                        // Mesas
                        .requestMatchers(HttpMethod.GET, "/api/mesas/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/mesas/**").hasAnyRole("OWNER", "MANAGER")

                        // Visualização pública do cardápio
                        .requestMatchers(HttpMethod.GET, "/api/cardapio/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/uploads/**").permitAll() 

                        // Gerenciamento do cardápio restrito para admins
                        .requestMatchers(HttpMethod.POST, "/api/cardapio/**").hasAnyRole("OWNER", "MANAGER")
                        .requestMatchers(HttpMethod.PUT, "/api/cardapio/**").hasAnyRole("OWNER", "MANAGER")
                        .requestMatchers(HttpMethod.PATCH, "/api/cardapio/**").hasAnyRole("OWNER", "MANAGER")
                        .requestMatchers(HttpMethod.DELETE, "/api/cardapio/**").hasAnyRole("OWNER", "MANAGER")

                        // Mensageria
                        .requestMatchers(HttpMethod.GET, "/api/mensagens/stream").hasAnyRole("CHEF", "WAITER", "MANAGER", "OWNER")
                        .requestMatchers(HttpMethod.POST, "/api/mensagens").hasAnyRole("CHEF", "WAITER", "MANAGER", "OWNER")
                        .requestMatchers(HttpMethod.GET, "/api/mensagens/historico").hasAnyRole("CHEF", "WAITER", "MANAGER", "OWNER")

                        .anyRequest().authenticated())
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint))
                .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfig() {
        var configuration = new CorsConfiguration();

        // Em dev
        configuration.setAllowedOrigins(List.of("http://localhost:3000"));
        // Em produção, liste seus domínios: List.of("https://app.seudominio.com")

        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Content-Type", "Authorization", "Last-Event-ID"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return userRepository::findByUsername;
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        var authenticationProvider = new DaoAuthenticationProvider();
        authenticationProvider.setUserDetailsService(userDetailsService());
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}