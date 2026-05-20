package com.cozinhaconecta.controllers;

import com.cozinhaconecta.dtos.MesaRequestDTO;
import com.cozinhaconecta.dtos.PedidoResponseDTO;
import com.cozinhaconecta.models.Mesa;
import com.cozinhaconecta.services.MesaService;
import com.cozinhaconecta.services.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/mesas")
public class MesaController {

    private final MesaService mesaService;
    private final PedidoService pedidoService;

    public MesaController(MesaService mesaService, PedidoService pedidoService) {
        this.mesaService = mesaService;
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public ResponseEntity<List<Mesa>> listarMesas() {
        return ResponseEntity.ok(mesaService.listarMesas());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ResponseEntity<?> criarMesa(@Valid @RequestBody MesaRequestDTO mesaDTO) {
        try {
            Mesa novaMesa = mesaService.criarMesa(mesaDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(novaMesa);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erro interno ao criar mesa"));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ResponseEntity<?> atualizarMesa(
            @PathVariable String id,
            @Valid @RequestBody MesaRequestDTO mesaDTO) {

        try {
            Mesa mesaAtualizada = mesaService.atualizarMesa(id, mesaDTO);
            return ResponseEntity.ok(mesaAtualizada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erro interno ao atualizar mesa"));
        }
    }

    @PatchMapping("/ocupar/{numero}")
    public ResponseEntity<?> ocuparMesa(@PathVariable String numero) {
        Optional<Mesa> mesa = mesaService.ocuparMesa(numero);
        return mesa.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/liberar/{numero}")
    public ResponseEntity<?> liberarMesa(@PathVariable String numero) {
        Optional<Mesa> mesa = mesaService.liberarMesa(numero);
        return mesa.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ResponseEntity<?> deletarMesa(@PathVariable String id) {
        if (mesaService.deletarMesa(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{numeroMesa}/pedidos")
    public ResponseEntity<List<PedidoResponseDTO>> listarPedidosPorMesa(@PathVariable String numeroMesa) {
        List<PedidoResponseDTO> pedidos = pedidoService.listarPedidosPorMesa(numeroMesa);
        return ResponseEntity.ok(pedidos);
    }

}
