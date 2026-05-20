package com.cozinhaconecta.models;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Document(collection = "pagamentos")
public class Pagamento {

    @Id
    private String id;

    private String pedidoId;
    private String mesa;
    private BigDecimal valorTotal;
    private String metodoPagamento;
    private LocalDateTime dataFechamento;
}
