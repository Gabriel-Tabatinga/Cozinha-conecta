package com.cozinhaconecta.dtos;

import com.cozinhaconecta.models.PedidoStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class PedidoResponseDTO {
    private String id;
    private String nomeCliente;
    private String mesa;
    private String observacoes;
    private List<ItemDTO> itens;
    private PedidoStatus status;
    private LocalDateTime dataHora;

    private Map<String, LocalDateTime> historicoDeTrocaDeStatus;
    private Long tempoDePreparo;
    private boolean entregaConfirmada;
    private String garcomEntrega;

    @Data
    public static class ItemDTO {
        private String nome;
        private Integer quantidade;
        private String observacao;        
        private List<String> modificadores; 
    }
}
