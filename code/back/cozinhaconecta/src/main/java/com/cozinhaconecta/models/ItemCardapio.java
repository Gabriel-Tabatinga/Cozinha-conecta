package com.cozinhaconecta.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@Document(collection = "cardapio")
public class ItemCardapio {

    @Id
    private String id;
    private String nome;
    private String descricao;
    private BigDecimal preco;
    private List<String> nomesModificadores;
    private List<BigDecimal> precosModificadores;
    private String imagemUrl;

    public ItemCardapio(String nome, String descricao, BigDecimal preco,
    List<String> nomesModificadores, List<BigDecimal> precosModificadores) {
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.nomesModificadores = nomesModificadores;
        this.precosModificadores = precosModificadores;
    }
}