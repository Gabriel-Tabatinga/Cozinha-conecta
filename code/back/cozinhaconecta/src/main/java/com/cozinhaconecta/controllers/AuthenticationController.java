package com.cozinhaconecta.controllers;

import com.cozinhaconecta.dtos.AuthenticationDTO;
import com.cozinhaconecta.dtos.LoginResponseDTO;
import com.cozinhaconecta.dtos.RegisterDTO;
import com.cozinhaconecta.models.User;
import com.cozinhaconecta.models.UserRole;
import com.cozinhaconecta.repositories.UserRepository;
import com.cozinhaconecta.services.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

@RequestMapping("/auth")
@RequiredArgsConstructor
@Validated
@RestController
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final TokenService tokenService;

    // Ajuste para produção (HTTPS)
    private static final boolean SECURE_COOKIES = false; // true em prod
    private static final String SAME_SITE = "Lax";

    private static ResponseCookie buildCookie(String name, String value, long maxAgeSeconds, String path) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(SECURE_COOKIES)
                .sameSite(SAME_SITE)
                .path(path)
                .maxAge(Duration.ofSeconds(maxAgeSeconds))
                .build();
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody AuthenticationDTO loginAuthentication) {
        var authToken = new UsernamePasswordAuthenticationToken(
                loginAuthentication.username(),
                loginAuthentication.password());
        var auth = this.authenticationManager.authenticate(authToken);
        var user = (User) auth.getPrincipal();

        // Gera tokens
        var accessToken = tokenService.generateAccessToken(user);
        var refreshToken = tokenService.generateRefreshToken(user);

        // Cookies HttpOnly
        var accessCookie = buildCookie("accessToken", accessToken, 120 * 60, "/"); // 120 min
        var refreshCookie = buildCookie("refreshToken", refreshToken, 7 * 24 * 3600, "/auth"); // 7 dias

        // Role do usuário
        UserRole userRole = user.getRole();

        var body = new LoginResponseDTO(user.getName(), user.getUsername(), userRole);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, accessCookie.toString())
                .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                .body(body);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(
            @CookieValue(name = "refreshToken", required = false) String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(401).body(Map.of("message", "Refresh token ausente"));
        }
        try {
            var decoded = tokenService.verifyRefresh(refreshToken);
            String userId = decoded.getSubject(); // subject = ID (String)

            var userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(401).body(Map.of("message", "Usuário não encontrado"));
            }
            var user = userOpt.get();

            String newAccess = tokenService.generateAccessToken(user);
            var accessCookie = buildCookie("accessToken", newAccess, 120 * 60, "/");

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, accessCookie.toString())
                    .body(Map.of("token", newAccess));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("message", "Refresh inválido"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        // Limpa cookies
        var clearAccess = ResponseCookie.from("accessToken", "")
                .httpOnly(true).secure(SECURE_COOKIES).sameSite(SAME_SITE)
                .path("/").maxAge(0).build();
        var clearRefresh = ResponseCookie.from("refreshToken", "")
                .httpOnly(true).secure(SECURE_COOKIES).sameSite(SAME_SITE)
                .path("/auth").maxAge(0).build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, clearAccess.toString())
                .header(HttpHeaders.SET_COOKIE, clearRefresh.toString())
                .body(Map.of("ok", true));
    }

    @PreAuthorize("hasRole('OWNER') or " +
            "(hasRole('MANAGER') and #register.userRole() != null and " +
            "(#register.userRole() == T(com.cozinhaconecta.models.UserRole).CHEF or " +
            "#register.userRole() == T(com.cozinhaconecta.models.UserRole).WAITER))")
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterDTO register) {
        return registerUser(register);
    }

    @PreAuthorize("hasRole('OWNER')")
    @PostMapping("/admin-register")
    public ResponseEntity<?> adminRegister(@RequestBody RegisterDTO register) {
        return registerUser(register);
    }

    private ResponseEntity<?> registerUser(RegisterDTO register) {
        if (this.userRepository.findByUsername(register.username()) != null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username já em uso."));
        }
        if (register.userRole() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "userRole é obrigatório."));
        }

        String encryptedPassword = new BCryptPasswordEncoder().encode(register.password());

        User newUser = User.builder()
                .username(register.username())
                .password(encryptedPassword)
                .role(register.userRole())
                .birthDate(register.birthDate())
                .name(register.name())
                .lastName(register.lastName())
                .build();

        this.userRepository.save(newUser);

        return ResponseEntity.ok().build();
    }
}