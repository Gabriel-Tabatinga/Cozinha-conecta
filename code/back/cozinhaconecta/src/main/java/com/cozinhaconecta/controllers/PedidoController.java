package com.cozinhaconecta.controllers;

import com.cozinhaconecta.dtos.AtualizarStatusRequestDTO;
import com.cozinhaconecta.dtos.ConfirmarEntregaRequestDTO;
import com.cozinhaconecta.dtos.PedidoRequestDTO;
import com.cozinhaconecta.dtos.PedidoResponseDTO;
import com.cozinhaconecta.services.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping // Rota: POST /api/pedidos
    public ResponseEntity<PedidoResponseDTO> criarPedido(@Valid @RequestBody PedidoRequestDTO pedidoDTO) {
        PedidoResponseDTO novoPedido = pedidoService.criarNovoPedido(pedidoDTO);
        return new ResponseEntity<>(novoPedido, HttpStatus.CREATED);
    }

    @GetMapping // Rota: GET /api/pedidos
    public ResponseEntity<List<PedidoResponseDTO>> historicoPedidos() {
        List<PedidoResponseDTO> pedidos = pedidoService.listarPedidos();
        return new ResponseEntity<>(pedidos, HttpStatus.OK);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<PedidoResponseDTO> atualizarStatusPedido(
            @PathVariable String id,
            @Valid @RequestBody AtualizarStatusRequestDTO request) {

        PedidoResponseDTO pedidoAtualizado = pedidoService.atualizarStatus(id, request.getStatus());
        return new ResponseEntity<>(pedidoAtualizado, HttpStatus.OK);
    }


    @PatchMapping("/{id}/confirmar-entrega")
    public ResponseEntity<PedidoResponseDTO> confirmarEntrega(
            @PathVariable String id,
            @Valid @RequestBody ConfirmarEntregaRequestDTO request) {

        PedidoResponseDTO pedidoAtualizado = pedidoService.confirmarEntrega(id, request.getGarcomId());
        return new ResponseEntity<>(pedidoAtualizado, HttpStatus.OK);
    }
}
