package com.cozinhaconecta.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "mesas")
public class Mesa {

    @Id
    private String id;

    @Indexed(unique = true) 
    private String numero;
    
    private String nome;

    private MesaStatus status;

    private Integer capacidade; 

    public Mesa() {}

    // Construtores
    public Mesa(String numero, String nome, MesaStatus status, Integer capacidade) {
        this.numero = numero;
        this.nome = nome;
        this.status = status;
        this.capacidade = capacidade;
    }

    // Getters e Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getNome() { return nome; } 
    public void setNome(String nome) { this.nome = nome; }

    public MesaStatus getStatus() { return status; }
    public void setStatus(MesaStatus status) { this.status = status; }

    public Integer getCapacidade() { return capacidade; }
    public void setCapacidade(Integer capacidade) { this.capacidade = capacidade; }
}