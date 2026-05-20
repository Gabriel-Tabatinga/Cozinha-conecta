package com.cozinhaconecta.repositories;

import com.cozinhaconecta.models.Pedido;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import com.cozinhaconecta.models.PedidoStatus;

import java.util.List;

@Repository
public interface PedidoRepository extends MongoRepository<Pedido, String> {
    List<Pedido> findAllByOrderByDataHoraDesc();
    
    // Método adicionado para suportar a busca por mesa
    List<Pedido> findByMesaOrderByDataHoraDesc(String numeroMesa);

    List<Pedido> findByMesaAndStatusIn(String mesa, List<PedidoStatus> statusList);
}

