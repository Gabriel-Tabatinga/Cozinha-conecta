package com.cozinhaconecta.dtos;


import com.cozinhaconecta.models.UserRole;

public record LoginResponseDTO(String name, String username, UserRole role){
}
