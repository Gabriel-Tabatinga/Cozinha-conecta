package com.cozinhaconecta.dtos;

import com.cozinhaconecta.models.MesaStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MesaRequestDTO(
    @NotBlank(message = "Número da mesa é obrigatório")
    @Size(max = 10, message = "Número da mesa deve ter no máximo 10 caracteres")
    String numero,

    @NotBlank(message = "Nome da mesa é obrigatório")
    @Size(max = 50, message = "Nome da mesa deve ter no máximo 50 caracteres")
    String nome,

    @NotNull(message = "Capacidade é obrigatória")
    @Positive(message = "Capacidade deve ser positiva")
    Integer capacidade,
    
    @NotNull(message = "Status da mesa é obrigatório")
    MesaStatus status
) {
}
