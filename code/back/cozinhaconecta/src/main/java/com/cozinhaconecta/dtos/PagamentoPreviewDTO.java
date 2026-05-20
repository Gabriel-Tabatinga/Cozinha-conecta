package com.cozinhaconecta.dtos;

import java.math.BigDecimal;
import java.util.List;

public class PagamentoPreviewDTO {
    private BigDecimal valorTotal;
    private List<ItemPedidoPreviewDTO> itens;

    public PagamentoPreviewDTO() {}

    public PagamentoPreviewDTO(BigDecimal valorTotal, List<ItemPedidoPreviewDTO> itens) {
        this.valorTotal = valorTotal;
        this.itens = itens;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public List<ItemPedidoPreviewDTO> getItens() {
        return itens;
    }

    public void setItens(List<ItemPedidoPreviewDTO> itens) {
        this.itens = itens;
    }
}
