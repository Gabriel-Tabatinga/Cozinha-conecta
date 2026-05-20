package com.cozinhaconecta.dtos;

public class MetodoPagamentoDTO {
    private String metodoPagamento;

    public MetodoPagamentoDTO() {}

    public MetodoPagamentoDTO(String metodoPagamento) {
        this.metodoPagamento = metodoPagamento;
    }

    public String getMetodoPagamento() {
        return metodoPagamento;
    }

    public void setMetodoPagamento(String metodoPagamento) {
        this.metodoPagamento = metodoPagamento;
    }
}
