package com.cozinhaconecta.dtos;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class ItemPedidoPreviewDTO {
    private String nome;
    private int quantidade;
    private BigDecimal valor; // pode ser null

    public ItemPedidoPreviewDTO() {}

    public ItemPedidoPreviewDTO(String nome, int quantidade, BigDecimal valor) {
        this.nome = nome;
        this.quantidade = quantidade;
        this.valor = valor; // pode ser null, quando não quisermos mostrar preço individual
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }
}
