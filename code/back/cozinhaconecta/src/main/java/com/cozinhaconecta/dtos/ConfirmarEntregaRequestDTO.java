package com.cozinhaconecta.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ConfirmarEntregaRequestDTO {
    @NotBlank(message = "O ID ou nome do garçom é obrigatório")
    private String garcomId;
}
