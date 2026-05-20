package com.cozinhaconecta.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.List;

@Data
public class PedidoRequestDTO {

    @NotBlank(message = "O nome do cliente não pode ser vazio.")
    private String nomeCliente;

    @NotBlank(message = "O número da mesa não pode ser vazio.")
    private String mesa;
    private String observacoes;

    @NotEmpty(message = "O pedido deve conter pelo menos um item.")
    @Valid
    private List<ItemPedidoRequest> itens;

    @Data
    public static class ItemPedidoRequest {
        @NotBlank(message = "O ID do item do cardápio é obrigatório.")
        private String itemId;

        @NotNull(message = "A quantidade é obrigatória.")
        @Positive(message = "A quantidade deve ser maior que zero.")
        private Integer quantidade;
        private String observacao;          
        private List<String> modificadores; 
    }
}