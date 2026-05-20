package com.cozinhaconecta.repositories;

import com.cozinhaconecta.models.Pagamento;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PagamentoRepository extends MongoRepository<Pagamento, String> {

    // Retorna true se já existe um pagamento para o pedido
    boolean existsByPedidoId(String pedidoId);
}
