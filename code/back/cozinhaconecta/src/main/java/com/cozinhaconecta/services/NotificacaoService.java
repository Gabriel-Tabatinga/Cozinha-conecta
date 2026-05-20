package com.cozinhaconecta.services;


import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificacaoService {
    private final SimpMessagingTemplate messagingTemplate;


    public void notificarNovoPedido(Long usuarioId, String mensagem) {
        Map<String, Object> notificacao = criarNotificacao("NOVO_PEDIDO", mensagem);

        if (usuarioId != null) {
            messagingTemplate.convertAndSend(
                    "/topic/pedidos/" + usuarioId,
                    notificacao
            );
        } else {
            messagingTemplate.convertAndSend(
                    "/topic/pedidos",
                    notificacao
            );
        }
    }


    public void notificarNovaMensagem(Long usuarioId, String mensagem) {
        Map<String, Object> notificacao = criarNotificacao("NOVA_MENSAGEM", mensagem);

        if (usuarioId != null) {
            messagingTemplate.convertAndSend(
                    "/topic/mensagens/" + usuarioId,
                    notificacao
            );
        } else {

            messagingTemplate.convertAndSend(
                    "/topic/mensagens",
                    notificacao
            );
        }
    }


    public void notificarUsuario(String usuarioId, String tipo, String mensagem) {
        Map<String, Object> notificacao = criarNotificacao(tipo, mensagem);

        messagingTemplate.convertAndSendToUser(
                usuarioId,
                "/queue/notificacoes",
                notificacao
        );
    }


    public void notificarTopico(String topico, String tipo, String mensagem) {
        Map<String, Object> notificacao = criarNotificacao(tipo, mensagem);

        messagingTemplate.convertAndSend(
                topico,
                notificacao
        );
    }


    private Map<String, Object> criarNotificacao(String tipo, String mensagem) {
        Map<String, Object> notificacao = new HashMap<>();
        notificacao.put("tipo", tipo);
        notificacao.put("mensagem", mensagem);
        notificacao.put("timestamp", LocalDateTime.now().toString());
        return notificacao;
    }

}