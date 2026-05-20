package com.cozinhaconecta.controllers;

import com.cozinhaconecta.models.User;
import com.cozinhaconecta.models.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificacaoControllerTest {

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Mock
    private Authentication authentication;

    @Mock
    private SimpMessageHeaderAccessor headerAccessor;

    @Captor
    private ArgumentCaptor<Map<String, Object>> messageCaptor;

    private NotificacaoController notificacaoController;

    @BeforeEach
    void setUp() {
        notificacaoController = new NotificacaoController(messagingTemplate);
    }

    @Test
    void deveConfirmarConexaoQuandoUsuarioSeConecta() {
        String usuarioId = "123";
        Map<String, Object> payload = new HashMap<>();
        payload.put("usuarioId", usuarioId);

        Map<String, Object> sessionAttributes = new HashMap<>();
        when(headerAccessor.getSessionAttributes()).thenReturn(sessionAttributes);

        notificacaoController.conectar(payload, headerAccessor);

        verify(messagingTemplate).convertAndSendToUser(
            eq(usuarioId),
            eq("/queue/notificacoes"),
            messageCaptor.capture()
        );

        Map<String, Object> response = messageCaptor.getValue();
        assertEquals("conexao_confirmada", response.get("tipo"));
        assertEquals("Conectado ao sistema de notificações", response.get("mensagem"));
        assertNotNull(response.get("timestamp"));
        assertEquals(usuarioId, sessionAttributes.get("usuarioId"));
    }

    @Test
    void naoDeveConfirmarConexaoQuandoUsuarioIdForNulo() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("usuarioId", null);

        notificacaoController.conectar(payload, headerAccessor);

        verify(messagingTemplate, never()).convertAndSendToUser(
            anyString(),
            anyString(),
            any()
        );
    }

    @Test
    void deveResponderAoPingComPong() {
        String usuarioId = "123";
        Map<String, Object> payload = new HashMap<>();
        payload.put("usuarioId", usuarioId);

        notificacaoController.ping(payload);

        verify(messagingTemplate).convertAndSendToUser(
            eq(usuarioId),
            eq("/queue/notificacoes"),
            messageCaptor.capture()
        );

        Map<String, Object> response = messageCaptor.getValue();
        assertEquals("pong", response.get("tipo"));
        assertNotNull(response.get("timestamp"));
    }

    @Test
    void naoDeveResponderAoPingQuandoUsuarioIdForNulo() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("usuarioId", null);

        notificacaoController.ping(payload);

        verify(messagingTemplate, never()).convertAndSendToUser(
            anyString(),
            anyString(),
            any()
        );
    }

    @Test
    void deveRetornarStatusCompleto() {
        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn("1");
        when(mockUser.getRole()).thenReturn(UserRole.MANAGER);
        when(authentication.getPrincipal()).thenReturn(mockUser);
        when(authentication.isAuthenticated()).thenReturn(true);

        Map<String, Object> status = notificacaoController.status(authentication);

        assertEquals("online", status.get("status"));
        assertNotNull(status.get("timestamp"));
        assertEquals("/ws", status.get("websocketEndpoint"));
        assertEquals("1", status.get("usuarioConectado"));
        assertEquals(UserRole.MANAGER.toString(), status.get("role"));

        @SuppressWarnings("unchecked")
        Map<String, String> topicos = (Map<String, String>) status.get("topicos");
        assertNotNull(topicos);
        assertEquals("/topic/pedidos/{usuarioId}", topicos.get("pedidos"));
        assertEquals("/topic/mensagens/{usuarioId}", topicos.get("mensagens"));
        assertEquals("/topic/cozinha", topicos.get("cozinha"));
        assertEquals("/user/queue/notificacoes", topicos.get("notificacoesUsuario"));
    }

    @Test
    void deveRetornarStatusSemUsuario() {
        Map<String, Object> status = notificacaoController.status(null);

        assertEquals("online", status.get("status"));
        assertNotNull(status.get("timestamp"));
        assertEquals("/ws", status.get("websocketEndpoint"));
        assertNull(status.get("usuarioConectado"));
        assertNull(status.get("role"));

        @SuppressWarnings("unchecked")
        Map<String, String> topicos = (Map<String, String>) status.get("topicos");
        assertNotNull(topicos);
    }
}
