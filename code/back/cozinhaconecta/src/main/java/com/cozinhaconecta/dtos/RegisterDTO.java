package com.cozinhaconecta.dtos;

import com.cozinhaconecta.models.UserRole;

import java.time.LocalDate;

public record RegisterDTO(String name,
                          String lastName,
                          String username,
                          String password,
                          String email,
                          UserRole userRole,
                          LocalDate birthDate) {
}
