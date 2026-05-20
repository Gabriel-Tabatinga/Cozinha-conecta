package com.cozinhaconecta.dtos;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ItemCardapioResponseDTO {
    private String id;
    private String nome;
    private String descricao;
    private BigDecimal preco;
    private List<String> nomesModificadores;
    private List<BigDecimal> precosModificadores;
    private String imagemUrl;
}