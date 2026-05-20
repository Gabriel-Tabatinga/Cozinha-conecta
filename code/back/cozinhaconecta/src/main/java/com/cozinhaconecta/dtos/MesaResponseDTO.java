package com.cozinhaconecta.dtos;

import com.cozinhaconecta.models.MesaStatus;

public record MesaResponseDTO(
    String numero,
    String nome,
    int quantCadeiras,
    MesaStatus status
) {
}
