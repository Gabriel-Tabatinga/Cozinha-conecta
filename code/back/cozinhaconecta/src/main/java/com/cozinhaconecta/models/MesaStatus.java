package com.cozinhaconecta.models;

public enum MesaStatus {

    OCUPADA("ocupada"),
    LIVRE("livre"),
    LIMPANDO("limpando");

    private final String status;

    MesaStatus(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
