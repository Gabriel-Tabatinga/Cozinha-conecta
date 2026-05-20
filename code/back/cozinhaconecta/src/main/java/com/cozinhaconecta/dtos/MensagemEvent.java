package com.cozinhaconecta.dtos;

import java.time.Instant;

public record MensagemEvent(
        String id,
        String canal,
        String remetente,
        String conteudo,
        Instant horario
) {
}
