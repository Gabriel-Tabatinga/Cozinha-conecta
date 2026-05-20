package com.cozinhaconecta.repositories;

import com.cozinhaconecta.models.Mesa;
import com.cozinhaconecta.models.MesaStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MesaRepository extends MongoRepository<Mesa, String> {
    
    // Busca mesas por status usando o Enum
    List<Mesa> findByStatus(MesaStatus status);
    
    // Retorna um Optional para tratar casos onde a mesa não é encontrada
    Optional<Mesa> findByNumero(String numero);
}
