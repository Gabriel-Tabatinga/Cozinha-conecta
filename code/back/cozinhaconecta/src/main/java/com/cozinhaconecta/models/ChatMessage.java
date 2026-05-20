package com.cozinhaconecta.models;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "chat_messages")
@CompoundIndexes({
        @CompoundIndex(name = "canal_horario_desc_idx", def = "{ 'canal': 1, 'horario': -1 }"),
        @CompoundIndex(name = "canal_horario_asc_idx",  def = "{ 'canal': 1, 'horario':  1 }")
})
public class ChatMessage {
    @Id
    private String id;
    private String canal;
    private String remetente;
    private String conteudo;
    private Instant horario;
}