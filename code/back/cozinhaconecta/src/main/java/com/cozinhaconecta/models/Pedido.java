package com.cozinhaconecta.models;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Data
@Document(collection = "pedidos")
public class Pedido {

    @Id
    private String id;
    private String nomeCliente;
    private String mesa;
    private List<ItemPedido> itens;
    private PedidoStatus status;
    private boolean pago = false;
    private LocalDateTime dataHora;
    private Map<String, LocalDateTime> historicoDeTrocaDeStatus = new HashMap<>();
    private Long tempoDePreparo;
    private boolean entregaConfirmada = false;
    private String garcomEntrega;

    @Data
    public static class ItemPedido {
        private String nome;
        private Integer quantidade;
        private String observacao;          
        private List<String> modificadores; 
    }
}
