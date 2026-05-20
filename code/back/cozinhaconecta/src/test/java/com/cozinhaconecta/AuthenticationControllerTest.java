package com.cozinhaconecta;

import com.cozinhaconecta.controllers.AuthenticationController;
import com.cozinhaconecta.dtos.AuthenticationDTO;
import com.cozinhaconecta.dtos.LoginResponseDTO;
import com.cozinhaconecta.models.User;
import com.cozinhaconecta.models.UserRole;
import com.cozinhaconecta.repositories.UserRepository;
import com.cozinhaconecta.services.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthenticationControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private AuthenticationController authenticationController;

    private User mockUser;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        mockUser = User.builder()
                .id("123")
                .username("garcom1")
                .password("senha123")
                .name("CozinhaConectaGarcom")
                .role(UserRole.WAITER)
                .build();
    }

    @Test
    @DisplayName("Deve autenticar o usuário e retornar tokens válidos no login")
    void testLogin_Success() {
        AuthenticationDTO dto = new AuthenticationDTO("garcom1", "senha123");

        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(mockUser);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        when(tokenService.generateAccessToken(mockUser)).thenReturn("access-token-mock");
        when(tokenService.generateRefreshToken(mockUser)).thenReturn("refresh-token-mock");

        ResponseEntity<LoginResponseDTO> response = authenticationController.login(dto);

        assertEquals(200, response.getStatusCode().value()); 
        assertNotNull(response.getHeaders().get("Set-Cookie"));
        assertNotNull(response.getBody());
        assertEquals("CozinhaConectaGarcom", response.getBody().name());
        assertEquals("garcom1", response.getBody().username());
        assertEquals(UserRole.WAITER, response.getBody().role());

        verify(tokenService, times(1)).generateAccessToken(mockUser);
        verify(tokenService, times(1)).generateRefreshToken(mockUser);
    }


    @Test
    @DisplayName("Deve retornar 401 quando o token de refresh for inválido")
    void testRefreshToken_Invalid() {
        when(tokenService.verifyRefresh("token-invalido"))
                .thenThrow(new RuntimeException("Invalid token"));

        ResponseEntity<?> response = authenticationController.refreshToken("token-invalido");

        assertEquals(401, response.getStatusCode().value()); 
        assertTrue(response.getBody().toString().contains("Refresh inválido"));
    }

    @Test
    @DisplayName("Deve limpar cookies no logout")
    void testLogout() {
        ResponseEntity<?> response = authenticationController.logout();

        assertEquals(200, response.getStatusCode().value()); 
        assertTrue(response.getHeaders().containsKey("Set-Cookie"));
        assertTrue(response.getBody().toString().contains("ok=true"));
    }
}
