package com.cozinhaconecta.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum UserRole {
    OWNER("proprietário"),
    MANAGER("gerente"),
    WAITER("garcom"),
    CHEF("cozinheiro");

    private final String role;

    UserRole(String role){
        this.role = role;
    }

    @JsonValue
    public String toJson() {
        return this.name(); //return this.role;
    }

    @JsonCreator
    public static UserRole fromJson(String value) {
        if (value == null) return null;
        String v = value.trim();
        for (UserRole r : values()) {
            if (r.name().equalsIgnoreCase(v) || r.role.equalsIgnoreCase(v)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Role inválido: " + value);
    }
}
