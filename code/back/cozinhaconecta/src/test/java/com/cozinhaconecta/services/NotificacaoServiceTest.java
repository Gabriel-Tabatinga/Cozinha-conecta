package com.cozinhaconecta.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class NotificacaoServiceTest {

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Captor
    private ArgumentCaptor<Map<String, Object>> notificacaoCaptor;

    private NotificacaoService notificacaoService;

    @BeforeEach
    void setUp() {
        notificacaoService = new NotificacaoService(messagingTemplate);
    }

    @Test
    void deveNotificarNovoPedidoParaUsuarioEspecifico() {

        Long usuarioId = 123L;
        String mensagem = "Novo pedido criado";


        notificacaoService.notificarNovoPedido(usuarioId, mensagem);

        verify(messagingTemplate).convertAndSend(
            eq("/topic/pedidos/" + usuarioId),
            notificacaoCaptor.capture()
        );

        Map<String, Object> notificacao = notificacaoCaptor.getValue();
        assertEquals("NOVO_PEDIDO", notificacao.get("tipo"));
        assertEquals(mensagem, notificacao.get("mensagem"));
        assertNotNull(notificacao.get("timestamp"));
    }

    @Test
    void deveNotificarNovoPedidoParaTodos() {

        String mensagem = "Novo pedido criado";


        notificacaoService.notificarNovoPedido(null, mensagem);


        verify(messagingTemplate).convertAndSend(
            eq("/topic/pedidos"),
            notificacaoCaptor.capture()
        );

        Map<String, Object> notificacao = notificacaoCaptor.getValue();
        assertEquals("NOVO_PEDIDO", notificacao.get("tipo"));
        assertEquals(mensagem, notificacao.get("mensagem"));
        assertNotNull(notificacao.get("timestamp"));
    }

    @Test
    void deveNotificarNovaMensagemParaUsuarioEspecifico() {

        Long usuarioId = 123L;
        String mensagem = "Nova mensagem recebida";


        notificacaoService.notificarNovaMensagem(usuarioId, mensagem);


        verify(messagingTemplate).convertAndSend(
            eq("/topic/mensagens/" + usuarioId),
            notificacaoCaptor.capture()
        );

        Map<String, Object> notificacao = notificacaoCaptor.getValue();
        assertEquals("NOVA_MENSAGEM", notificacao.get("tipo"));
        assertEquals(mensagem, notificacao.get("mensagem"));
        assertNotNull(notificacao.get("timestamp"));
    }

    @Test
    void deveNotificarNovaMensagemParaTodos() {

        String mensagem = "Nova mensagem recebida";


        notificacaoService.notificarNovaMensagem(null, mensagem);


        verify(messagingTemplate).convertAndSend(
            eq("/topic/mensagens"),
            notificacaoCaptor.capture()
        );

        Map<String, Object> notificacao = notificacaoCaptor.getValue();
        assertEquals("NOVA_MENSAGEM", notificacao.get("tipo"));
        assertEquals(mensagem, notificacao.get("mensagem"));
        assertNotNull(notificacao.get("timestamp"));
    }

    @Test
    void deveNotificarUsuarioEspecifico() {

        String usuarioId = "123";
        String tipo = "ALERTA";
        String mensagem = "Mensagem de alerta";


        notificacaoService.notificarUsuario(usuarioId, tipo, mensagem);


        verify(messagingTemplate).convertAndSendToUser(
            eq(usuarioId),
            eq("/queue/notificacoes"),
            notificacaoCaptor.capture()
        );

        Map<String, Object> notificacao = notificacaoCaptor.getValue();
        assertEquals(tipo, notificacao.get("tipo"));
        assertEquals(mensagem, notificacao.get("mensagem"));
        assertNotNull(notificacao.get("timestamp"));
    }

    @Test
    void deveNotificarTopico() {

        String topico = "/topic/test";
        String tipo = "INFO";
        String mensagem = "Mensagem informativa";


        notificacaoService.notificarTopico(topico, tipo, mensagem);


        verify(messagingTemplate).convertAndSend(
            eq(topico),
            notificacaoCaptor.capture()
        );

        Map<String, Object> notificacao = notificacaoCaptor.getValue();
        assertEquals(tipo, notificacao.get("tipo"));
        assertEquals(mensagem, notificacao.get("mensagem"));
        assertNotNull(notificacao.get("timestamp"));
    }
}
