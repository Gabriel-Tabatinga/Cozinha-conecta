package com.cozinhaconecta.controllers;

import com.cozinhaconecta.dtos.EnviarMensagemDTO;
import com.cozinhaconecta.dtos.MensagemEvent;
import com.cozinhaconecta.models.ChatMessage;
import com.cozinhaconecta.models.User;
import com.cozinhaconecta.repositories.ChatMessageRepository;
import com.cozinhaconecta.services.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/mensagens")
@RequiredArgsConstructor
public class MensageriaController {

    private final ChatService chatService;
    private final ChatMessageRepository chatMessageRepository;

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestParam String canal) {
        return chatService.subscribe(canal);
    }

    @GetMapping("/historico")
    public ResponseEntity<List<MensagemEvent>> historico(
            @RequestParam String canal,
            @RequestParam(name = "before", required = false) Long beforeEpochMs,
            @RequestParam(name = "limit", defaultValue = "50") int limit) {

        Instant before = (beforeEpochMs != null) ? Instant.ofEpochMilli(beforeEpochMs) : Instant.now();
        int pageSize = Math.min(Math.max(limit, 1), 200);

        var page = chatMessageRepository
                .findByCanalAndHorarioLessThanOrderByHorarioDesc(canal, before, PageRequest.of(0, pageSize));

        var listDesc = new ArrayList<>(page.getContent());
        Collections.reverse(listDesc);

        var events = listDesc.stream()
                .map(m -> new MensagemEvent(m.getId(), m.getCanal(), m.getRemetente(), m.getConteudo(), m.getHorario()))
                .toList();

        return ResponseEntity.ok(events);
    }

    @PostMapping
    public ResponseEntity<Void> enviar(@Valid @RequestBody EnviarMensagemDTO dto, Authentication authentication) {
        var principal = (User) authentication.getPrincipal();
        String remetente = (principal.getName() != null && !principal.getName().isBlank())
                ? principal.getName()
                : principal.getUsername();

        var event = new MensagemEvent(
                UUID.randomUUID().toString(),
                dto.canal(),
                remetente,
                dto.conteudo(),
                Instant.now()
        );

        // 1) Persiste no Mongo
        var entity = ChatMessage.builder()
                .id(event.id())
                .canal(event.canal())
                .remetente(event.remetente())
                .conteudo(event.conteudo())
                .horario(event.horario())
                .build();
        chatMessageRepository.save(entity);

        // 2) Poda: se passou de 50 no canal, apaga as 10 mais antigas
        try {
            long total = chatMessageRepository.countByCanal(dto.canal());
            if (total > 50) {
                var antigas = chatMessageRepository.findTop10ByCanalOrderByHorarioAsc(dto.canal());
                if (!antigas.isEmpty()) {
                    chatMessageRepository.deleteAllById(
                            antigas.stream().map(ChatMessage::getId).toList()
                    );
                }
            }
        } catch (Exception e) {
        }

        // 3) Publica no RabbitMQ
        chatService.publishToBroker(event);

        return ResponseEntity.accepted().build();
    }
}