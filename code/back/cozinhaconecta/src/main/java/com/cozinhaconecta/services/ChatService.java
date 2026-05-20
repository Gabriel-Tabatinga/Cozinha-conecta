package com.cozinhaconecta.services;

import com.cozinhaconecta.dtos.MensagemEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final RabbitTemplate rabbitTemplate;
    private final TopicExchange chatExchange;
    private final NotificacaoService notificacaoService;

    // Assinantes SSE por canal (em memória, por instância)
    private final Map<String, CopyOnWriteArrayList<SseEmitter>> emittersByChannel = new ConcurrentHashMap<>();

    public SseEmitter subscribe(String canal) {
        SseEmitter emitter = new SseEmitter(0L);
        emittersByChannel.computeIfAbsent(canal, c -> new CopyOnWriteArrayList<>()).add(emitter);

        emitter.onCompletion(() -> removeEmitter(canal, emitter));
        emitter.onTimeout(() -> removeEmitter(canal, emitter));
        emitter.onError((ex) -> removeEmitter(canal, emitter));

        try {
            emitter.send(SseEmitter.event().name("ping").data("ok"));
        } catch (IOException ignored) {}

        return emitter;
    }

    private void removeEmitter(String canal, SseEmitter emitter) {
        var list = emittersByChannel.get(canal);
        if (list != null) list.remove(emitter);
    }

    // Publica no broker (NÃO envia direto para SSE para evitar duplicação)
    public void publishToBroker(MensagemEvent event) {
        String routingKey = "chat." + event.canal(); // ex: chat.cozinha-salao
        rabbitTemplate.convertAndSend(chatExchange.getName(), routingKey, event);
    }

    // Consumidor do broker: entrega aos SSE locais
    @RabbitListener(queues = "#{chatQueue.name}")
    public void onBrokerMessage(MensagemEvent event) {
        var list = emittersByChannel.getOrDefault(event.canal(), new CopyOnWriteArrayList<>());
        for (var emitter : list) {
            try {
                emitter.send(SseEmitter.event()
                        .name("mensagem")
                        .id(event.id())
                        .data(event));
            } catch (IOException e) {
                emitter.completeWithError(e);
            }
        }


        String mensagemNotificacao = String.format(
            "Nova mensagem de %s no canal %s",
            event.remetente(),
            event.canal()
        );
        notificacaoService.notificarNovaMensagem(null, mensagemNotificacao);
    }
}