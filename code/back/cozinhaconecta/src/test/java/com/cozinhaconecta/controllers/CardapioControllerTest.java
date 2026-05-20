package com.cozinhaconecta.controllers;

import com.cozinhaconecta.dtos.ItemCardapioRequestDTO;
import com.cozinhaconecta.dtos.ItemCardapioResponseDTO;
import com.cozinhaconecta.services.CardapioService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CardapioControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CardapioService cardapioService;

    @InjectMocks
    private CardapioController cardapioController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private ItemCardapioRequestDTO requestDTO;
    private ItemCardapioResponseDTO responseDTO;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(cardapioController).build();

        requestDTO = new ItemCardapioRequestDTO();
        requestDTO.setNome("Pizza Margherita");
        requestDTO.setDescricao("Clássica com queijo e manjericão");
        requestDTO.setPreco(BigDecimal.valueOf(45.0));

        responseDTO = new ItemCardapioResponseDTO();
        responseDTO.setId("abc123");
        responseDTO.setNome("Pizza Margherita");
        responseDTO.setDescricao("Clássica com queijo e manjericão");
        responseDTO.setPreco(BigDecimal.valueOf(45.0));
    }

    @Test
    @DisplayName("Deve criar um novo item no cardápio (POST /api/cardapio)")
    void deveCriarItem() throws Exception {
        when(cardapioService.criarItem(any(ItemCardapioRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/cardapio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("abc123"))
                .andExpect(jsonPath("$.nome").value("Pizza Margherita"))
                .andExpect(jsonPath("$.preco").value(45.0));

        verify(cardapioService, times(1)).criarItem(any());
    }

    @Test
    @DisplayName("Deve listar todos os itens (GET /api/cardapio)")
    void deveListarItens() throws Exception {
        when(cardapioService.listarItens()).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/cardapio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Pizza Margherita"));

        verify(cardapioService, times(1)).listarItens();
    }

    @Test
    @DisplayName("Deve remover um item pelo ID (DELETE /api/cardapio/{id})")
    void deveRemoverItem() throws Exception {
        doNothing().when(cardapioService).deletarItem("abc123");

        mockMvc.perform(delete("/api/cardapio/{id}", "abc123"))
                .andExpect(status().isNoContent());

        verify(cardapioService, times(1)).deletarItem("abc123");
    }

    @Test
    @DisplayName("Deve atualizar um item existente (PUT /api/cardapio/{id})")
    void deveAtualizarItem() throws Exception {
        when(cardapioService.atualizarItem(eq("abc123"), any(ItemCardapioRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(put("/api/cardapio/{id}", "abc123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("abc123"))
                .andExpect(jsonPath("$.nome").value("Pizza Margherita"));

        verify(cardapioService, times(1)).atualizarItem(eq("abc123"), any());
    }
}
