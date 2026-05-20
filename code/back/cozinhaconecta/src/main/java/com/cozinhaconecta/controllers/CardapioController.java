package com.cozinhaconecta.controllers;

import com.cozinhaconecta.dtos.ItemCardapioRequestDTO;
import com.cozinhaconecta.dtos.ItemCardapioResponseDTO;
import com.cozinhaconecta.services.CardapioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/cardapio")
public class CardapioController {

    private final CardapioService cardapioService;

    @Autowired
    public CardapioController(CardapioService cardapioService) {
        this.cardapioService = cardapioService;
    }

    @PostMapping
    public ResponseEntity<ItemCardapioResponseDTO> adicionarItem(@Valid @RequestBody ItemCardapioRequestDTO requestDTO) {
        ItemCardapioResponseDTO novoItem = cardapioService.criarItem(requestDTO);
        return new ResponseEntity<>(novoItem, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ItemCardapioResponseDTO>> listarItens() {
        List<ItemCardapioResponseDTO> itens = cardapioService.listarItens();
        return ResponseEntity.ok(itens);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removerItem(@PathVariable String id) {
        cardapioService.deletarItem(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ItemCardapioResponseDTO> atualizarItem(
            @PathVariable String id,
            @Valid @RequestBody ItemCardapioRequestDTO requestDTO) {
        ItemCardapioResponseDTO itemAtualizado = cardapioService.atualizarItem(id, requestDTO);
        return ResponseEntity.ok(itemAtualizado);
    }

    @PostMapping(value = "/{id}/imagem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ItemCardapioResponseDTO> uploadImagem(
            @PathVariable String id,
            @RequestParam("arquivo") MultipartFile arquivo) {
        ItemCardapioResponseDTO atualizado = cardapioService.uploadImagem(id, arquivo);
        return ResponseEntity.ok(atualizado);
    }
}