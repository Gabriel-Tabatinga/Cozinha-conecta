package com.cozinhaconecta.controllers;

import com.cozinhaconecta.dtos.EnviarMensagemDTO;
import com.cozinhaconecta.dtos.MensagemEvent;
import com.cozinhaconecta.models.ChatMessage;
import com.cozinhaconecta.models.User;
import com.cozinhaconecta.models.UserRole;
import com.cozinhaconecta.repositories.ChatMessageRepository;
import com.cozinhaconecta.services.ChatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class MensageriaControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ChatService chatService;

    @Mock
    private ChatMessageRepository chatMessageRepository;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private MensageriaController mensageriaController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private User mockUser;
    private EnviarMensagemDTO enviarMensagemDTO;
    private ChatMessage chatMessage;
    private MensagemEvent mensagemEvent;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(mensageriaController).build();

        mockUser = User.builder()
                .id("user123")
                .username("garcom1")
                .password("senha123")
                .name("João Garçom")
                .role(UserRole.WAITER)
                .build();

        enviarMensagemDTO = new EnviarMensagemDTO("cozinha-salao", "Pedido 5 pronto!");

        Instant agora = Instant.now();
        mensagemEvent = new MensagemEvent(
                "msg123",
                "cozinha-salao",
                "João Garçom",
                "Pedido 5 pronto!",
                agora
        );

        chatMessage = ChatMessage.builder()
                .id("msg123")
                .canal("cozinha-salao")
                .remetente("João Garçom")
                .conteudo("Pedido 5 pronto!")
                .horario(agora)
                .build();
    }

    @Test
    @DisplayName("Deve criar um SSE stream para um canal específico (GET /api/mensagens/stream)")
    void deveRetornarStreamSSE() throws Exception {
        String canal = "cozinha-salao";
        SseEmitter mockEmitter = new SseEmitter();

        when(chatService.subscribe(canal)).thenReturn(mockEmitter);

        MvcResult result = mockMvc.perform(get("/api/mensagens/stream")
                        .param("canal", canal))
                .andExpect(status().isOk())
                .andExpect(request().asyncStarted())
                .andReturn();

        verify(chatService, times(1)).subscribe(canal);
    }

    @Test
    @DisplayName("Deve retornar histórico de mensagens de um canal (GET /api/mensagens/historico)")
    void deveRetornarHistorico() throws Exception {
        String canal = "cozinha-salao";
        Instant agora = Instant.now();


        List<ChatMessage> mensagens = List.of(
                ChatMessage.builder()
                        .id("msg2")
                        .canal(canal)
                        .remetente("User2")
                        .conteudo("Mensagem 2")
                        .horario(agora.minusSeconds(50))
                        .build(),
                ChatMessage.builder()
                        .id("msg1")
                        .canal(canal)
                        .remetente("User1")
                        .conteudo("Mensagem 1")
                        .horario(agora.minusSeconds(100))
                        .build()
        );

        Page<ChatMessage> page = new PageImpl<>(mensagens);

        when(chatMessageRepository.findByCanalAndHorarioLessThanOrderByHorarioDesc(
                eq(canal),
                any(Instant.class),
                any(PageRequest.class)
        )).thenReturn(page);


        mockMvc.perform(get("/api/mensagens/historico")
                        .param("canal", canal)
                        .param("limit", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value("msg1"))
                .andExpect(jsonPath("$[0].conteudo").value("Mensagem 1"))
                .andExpect(jsonPath("$[1].id").value("msg2"))
                .andExpect(jsonPath("$[1].conteudo").value("Mensagem 2"));

        verify(chatMessageRepository, times(1))
                .findByCanalAndHorarioLessThanOrderByHorarioDesc(
                        eq(canal),
                        any(Instant.class),
                        any(PageRequest.class)
                );
    }

    @Test
    @DisplayName("Deve retornar histórico com timestamp before customizado")
    void deveRetornarHistoricoComBeforeCustomizado() throws Exception {
        String canal = "cozinha-salao";
        long beforeMs = 1700000000000L;
        Instant beforeInstant = Instant.ofEpochMilli(beforeMs);

        List<ChatMessage> mensagens = new ArrayList<>();
        Page<ChatMessage> page = new PageImpl<>(mensagens);

        when(chatMessageRepository.findByCanalAndHorarioLessThanOrderByHorarioDesc(
                eq(canal),
                eq(beforeInstant),
                any(PageRequest.class)
        )).thenReturn(page);

        mockMvc.perform(get("/api/mensagens/historico")
                        .param("canal", canal)
                        .param("before", String.valueOf(beforeMs)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        verify(chatMessageRepository, times(1))
                .findByCanalAndHorarioLessThanOrderByHorarioDesc(
                        eq(canal),
                        eq(beforeInstant),
                        any(PageRequest.class)
                );
    }

    @Test
    @DisplayName("Deve limitar o histórico ao máximo de 200 mensagens")
    void deveLimitarHistoricoAoMaximo() throws Exception {
        String canal = "cozinha-salao";

        Page<ChatMessage> page = new PageImpl<>(List.of());

        when(chatMessageRepository.findByCanalAndHorarioLessThanOrderByHorarioDesc(
                eq(canal),
                any(Instant.class),
                argThat(pageable -> pageable.getPageSize() == 200)
        )).thenReturn(page);

        mockMvc.perform(get("/api/mensagens/historico")
                        .param("canal", canal)
                        .param("limit", "500")) // Tenta 500, mas deve limitar a 200
                .andExpect(status().isOk());

        verify(chatMessageRepository, times(1))
                .findByCanalAndHorarioLessThanOrderByHorarioDesc(
                        eq(canal),
                        any(Instant.class),
                        argThat(pageable -> pageable.getPageSize() == 200)
                );
    }

    @Test
    @DisplayName("Deve enviar mensagem e persistir no banco (POST /api/mensagens)")
    void deveEnviarMensagem() throws Exception {
        when(authentication.getPrincipal()).thenReturn(mockUser);
        when(chatMessageRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);
        when(chatMessageRepository.countByCanal(anyString())).thenReturn(10L);

        mockMvc.perform(post("/api/mensagens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(enviarMensagemDTO))
                        .principal(authentication))
                .andExpect(status().isAccepted());


        verify(chatMessageRepository, times(1)).save(argThat(msg ->
                msg.getCanal().equals("cozinha-salao") &&
                msg.getConteudo().equals("Pedido 5 pronto!") &&
                msg.getRemetente().equals("João Garçom")
        ));


        verify(chatService, times(1)).publishToBroker(argThat(event ->
                event.canal().equals("cozinha-salao") &&
                event.conteudo().equals("Pedido 5 pronto!") &&
                event.remetente().equals("João Garçom")
        ));
    }

    @Test
    @DisplayName("Deve usar username quando name não está disponível")
    void deveUsarUsernameQuandoNameNaoDisponivel() throws Exception {
        User userSemName = User.builder()
                .id("user456")
                .username("garcom2")
                .password("senha123")
                .name(null)
                .role(UserRole.WAITER)
                .build();

        when(authentication.getPrincipal()).thenReturn(userSemName);
        when(chatMessageRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);
        when(chatMessageRepository.countByCanal(anyString())).thenReturn(10L);

        mockMvc.perform(post("/api/mensagens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(enviarMensagemDTO))
                        .principal(authentication))
                .andExpect(status().isAccepted());

        verify(chatMessageRepository, times(1)).save(argThat(msg ->
                msg.getRemetente().equals("garcom2")
        ));
    }

    @Test
    @DisplayName("Deve podar mensagens antigas quando passar de 50 no canal")
    void devePodarMensagensAntigas() throws Exception {
        when(authentication.getPrincipal()).thenReturn(mockUser);
        when(chatMessageRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);
        when(chatMessageRepository.countByCanal("cozinha-salao")).thenReturn(55L); // Mais de 50

        List<ChatMessage> mensagensAntigas = List.of(
                ChatMessage.builder().id("old1").canal("cozinha-salao").horario(Instant.now().minusSeconds(1000)).build(),
                ChatMessage.builder().id("old2").canal("cozinha-salao").horario(Instant.now().minusSeconds(900)).build()
        );

        when(chatMessageRepository.findTop10ByCanalOrderByHorarioAsc("cozinha-salao"))
                .thenReturn(mensagensAntigas);

        mockMvc.perform(post("/api/mensagens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(enviarMensagemDTO))
                        .principal(authentication))
                .andExpect(status().isAccepted());

        verify(chatMessageRepository, times(1)).countByCanal("cozinha-salao");
        verify(chatMessageRepository, times(1)).findTop10ByCanalOrderByHorarioAsc("cozinha-salao");
        verify(chatMessageRepository, times(1)).deleteAllById(argThat(ids -> {
            List<String> idList = new ArrayList<>();
            ids.forEach(idList::add);
            return idList.contains("old1") && idList.contains("old2");
        }));
    }

    @Test
    @DisplayName("Não deve podar mensagens quando total é menor ou igual a 50")
    void naoDevePodarQuandoMenosQue50() throws Exception {
        when(authentication.getPrincipal()).thenReturn(mockUser);
        when(chatMessageRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);
        when(chatMessageRepository.countByCanal("cozinha-salao")).thenReturn(30L); // Menos de 50

        mockMvc.perform(post("/api/mensagens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(enviarMensagemDTO))
                        .principal(authentication))
                .andExpect(status().isAccepted());


        verify(chatMessageRepository, times(1)).countByCanal("cozinha-salao");
        verify(chatMessageRepository, never()).findTop10ByCanalOrderByHorarioAsc(anyString());
        verify(chatMessageRepository, never()).deleteAllById(anyList());
    }

    @Test
    @DisplayName("Deve continuar mesmo se a poda falhar")
    void deveContinuarSePodarFalhar() throws Exception {
        when(authentication.getPrincipal()).thenReturn(mockUser);
        when(chatMessageRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);
        when(chatMessageRepository.countByCanal("cozinha-salao")).thenThrow(new RuntimeException("Erro no MongoDB"));

        mockMvc.perform(post("/api/mensagens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(enviarMensagemDTO))
                        .principal(authentication))
                .andExpect(status().isAccepted());


        verify(chatService, times(1)).publishToBroker(any(MensagemEvent.class));
    }

    @Test
    @DisplayName("Deve gerar ID único para cada mensagem")
    void deveGerarIdUnico() throws Exception {
        when(authentication.getPrincipal()).thenReturn(mockUser);
        when(chatMessageRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);
        when(chatMessageRepository.countByCanal(anyString())).thenReturn(10L);

        mockMvc.perform(post("/api/mensagens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(enviarMensagemDTO))
                        .principal(authentication))
                .andExpect(status().isAccepted());

        verify(chatMessageRepository, times(1)).save(argThat(msg ->
                msg.getId() != null && !msg.getId().isEmpty()
        ));
    }

    @Test
    @DisplayName("Deve incluir timestamp atual na mensagem")
    void deveIncluirTimestamp() throws Exception {
        Instant antes = Instant.now();

        when(authentication.getPrincipal()).thenReturn(mockUser);
        when(chatMessageRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);
        when(chatMessageRepository.countByCanal(anyString())).thenReturn(10L);

        mockMvc.perform(post("/api/mensagens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(enviarMensagemDTO))
                        .principal(authentication))
                .andExpect(status().isAccepted());

        Instant depois = Instant.now();

        verify(chatMessageRepository, times(1)).save(argThat(msg ->
                msg.getHorario() != null &&
                !msg.getHorario().isBefore(antes) &&
                !msg.getHorario().isAfter(depois)
        ));
    }
}

