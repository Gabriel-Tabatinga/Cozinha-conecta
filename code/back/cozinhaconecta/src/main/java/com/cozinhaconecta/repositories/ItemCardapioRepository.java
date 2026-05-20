package com.cozinhaconecta.repositories;

import com.cozinhaconecta.models.ItemCardapio;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ItemCardapioRepository extends MongoRepository<ItemCardapio, String> {
    Optional<ItemCardapio> findByNome(String nome);
}