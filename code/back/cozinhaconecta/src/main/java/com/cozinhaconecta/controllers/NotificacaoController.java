package com.cozinhaconecta.controllers;

import com.cozinhaconecta.models.User;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class NotificacaoController {

    private final SimpMessagingTemplate messagingTemplate;


    @MessageMapping("/notificacoes/conectar")
    public void conectar(@Payload Map<String, Object> payload, SimpMessageHeaderAccessor headerAccessor) {

        String usuarioId = (String) payload.get("usuarioId");

        if (usuarioId != null && headerAccessor.getSessionAttributes() != null) {

            headerAccessor.getSessionAttributes().put("usuarioId", usuarioId);


            Map<String, Object> resposta = new HashMap<>();
            resposta.put("tipo", "conexao_confirmada");
            resposta.put("mensagem", "Conectado ao sistema de notificações");
            resposta.put("timestamp", LocalDateTime.now().toString());

            messagingTemplate.convertAndSendToUser(
                usuarioId,
                "/queue/notificacoes",
                resposta
            );
        }
    }


    @MessageMapping("/notificacoes/ping")
    public void ping(@Payload Map<String, Object> payload) {
        String usuarioId = (String) payload.get("usuarioId");

        if (usuarioId != null) {
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("tipo", "pong");
            resposta.put("timestamp", LocalDateTime.now().toString());

            messagingTemplate.convertAndSendToUser(
                usuarioId,
                "/queue/notificacoes",
                resposta
            );
        }
    }


    @GetMapping("/api/notificacoes/status")
    @ResponseBody
    public Map<String, Object> status(Authentication authentication) {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "online");
        status.put("timestamp", LocalDateTime.now().toString());
        status.put("websocketEndpoint", "/ws");
        status.put("topicos", Map.of(
            "pedidos", "/topic/pedidos/{usuarioId}",
            "mensagens", "/topic/mensagens/{usuarioId}",
            "cozinha", "/topic/cozinha",
            "notificacoesUsuario", "/user/queue/notificacoes"
        ));

        if (authentication != null && authentication.isAuthenticated()) {
            User user = (User) authentication.getPrincipal();
            status.put("usuarioConectado", user.getId());
            status.put("role", user.getRole().toString());
        }

        return status;
    }
}
