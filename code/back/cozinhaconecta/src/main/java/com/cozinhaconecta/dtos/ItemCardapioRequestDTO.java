package com.cozinhaconecta.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ItemCardapioRequestDTO {

    @NotBlank(message = "O nome do item não pode ser vazio.")
    private String nome;

    private String descricao;

    @NotNull(message = "O preço não pode ser nulo.")
    @Positive(message = "O preço deve ser um valor positivo.")
    private BigDecimal preco;
    private List<String> nomesModificadores;
    private List<BigDecimal> precosModificadores;
    private String imagemUrl;
}