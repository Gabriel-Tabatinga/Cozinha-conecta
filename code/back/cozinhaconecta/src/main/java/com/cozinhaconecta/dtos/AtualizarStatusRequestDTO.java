package com.cozinhaconecta.dtos;

import com.cozinhaconecta.models.PedidoStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AtualizarStatusRequestDTO {
    @NotNull
    private PedidoStatus status;
}