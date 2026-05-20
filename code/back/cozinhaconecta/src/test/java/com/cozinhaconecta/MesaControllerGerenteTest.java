package com.cozinhaconecta;

import com.cozinhaconecta.controllers.MesaController;
import com.cozinhaconecta.dtos.MesaRequestDTO;
import com.cozinhaconecta.models.Mesa;
import com.cozinhaconecta.models.MesaStatus;
import com.cozinhaconecta.services.MesaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class MesaControllerGerenteTest {

    @Mock
    private MesaService mesaService;

    @InjectMocks
    private MesaController mesaController;

    private Mesa mesaTeste;
    private MesaRequestDTO mesaRequestDTO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        mesaTeste = new Mesa();
        mesaTeste.setId("1");
        mesaTeste.setNumero("M1");
        mesaTeste.setNome("Mesa 1");
        mesaTeste.setCapacidade(4);
        mesaTeste.setStatus(MesaStatus.LIVRE);

        mesaRequestDTO = new MesaRequestDTO("M1", "Mesa 1", 4, MesaStatus.LIVRE);
    }

    @Test
    @DisplayName("Deve criar uma mesa com sucesso")
    void criarMesa_Sucesso() {
        when(mesaService.criarMesa(any(MesaRequestDTO.class))).thenReturn(mesaTeste);

        ResponseEntity<?> response = mesaController.criarMesa(mesaRequestDTO);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        Mesa mesa = (Mesa) response.getBody();
        assertNotNull(mesa);
        assertEquals("M1", mesa.getNumero());
        assertEquals("Mesa 1", mesa.getNome());
        assertEquals(4, mesa.getCapacidade());
        assertEquals(MesaStatus.LIVRE, mesa.getStatus());
    }

    @Test
    @DisplayName("Deve atualizar uma mesa existente")
    void atualizarMesa_Sucesso() {
        Mesa mesaAtualizada = new Mesa();
        mesaAtualizada.setId("1");
        mesaAtualizada.setNumero("M1");
        mesaAtualizada.setNome("Mesa 1 Atualizada");
        mesaAtualizada.setCapacidade(6);
        mesaAtualizada.setStatus(MesaStatus.OCUPADA);

        when(mesaService.atualizarMesa(any(String.class), any(MesaRequestDTO.class)))
                .thenReturn(mesaAtualizada);

        ResponseEntity<?> response = mesaController.atualizarMesa("1", mesaRequestDTO);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        Mesa mesa = (Mesa) response.getBody();
        assertNotNull(mesa);
        assertEquals("Mesa 1 Atualizada", mesa.getNome());
        assertEquals(6, mesa.getCapacidade());
        assertEquals(MesaStatus.OCUPADA, mesa.getStatus());
    }

    @Test
    @DisplayName("Deve listar todas as mesas")
    void listarMesas_Sucesso() {
        when(mesaService.listarMesas()).thenReturn(java.util.List.of(mesaTeste));

        ResponseEntity<?> response = mesaController.listarMesas();
        assertEquals(HttpStatus.OK, response.getStatusCode());

        @SuppressWarnings("unchecked")
        java.util.List<Mesa> mesas = (java.util.List<Mesa>) response.getBody();
        assertNotNull(mesas);
        assertEquals(1, mesas.size());
        assertEquals("M1", mesas.get(0).getNumero());
    }
}
