package com.cozinhaconecta.controllers;

import com.cozinhaconecta.dtos.MesaRequestDTO;
import com.cozinhaconecta.dtos.PedidoResponseDTO;
import com.cozinhaconecta.models.Mesa;
import com.cozinhaconecta.models.MesaStatus;
import com.cozinhaconecta.services.MesaService;
import com.cozinhaconecta.services.PedidoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest
public class MesaControllerTest {

    @Mock
    private MesaService mesaService;

    @Mock
    private PedidoService pedidoService;

    @InjectMocks
    private MesaController mesaController;

    private Mesa mesaTeste;
    private MesaRequestDTO mesaRequestDTO;

    @BeforeEach
    void setUp() {
        mesaTeste = new Mesa();
        mesaTeste.setId("1");
        mesaTeste.setNumero("M1");
        mesaTeste.setNome("Mesa 1");
        mesaTeste.setCapacidade(4);
        mesaTeste.setStatus(MesaStatus.LIVRE);

        mesaRequestDTO = new MesaRequestDTO("M1", "Mesa 1", 4, MesaStatus.LIVRE);
    }

    @Test
    void listarMesas_DeveRetornarListaDeMesas() {
        List<Mesa> mesas = Arrays.asList(mesaTeste);
        when(mesaService.listarMesas()).thenReturn(mesas);

        ResponseEntity<List<Mesa>> response = mesaController.listarMesas();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mesas, response.getBody());
    }

    @Test
    void criarMesa_QuandoDadosValidos_DeveRetornarMesaCriada() {
        when(mesaService.criarMesa(any(MesaRequestDTO.class))).thenReturn(mesaTeste);

        ResponseEntity<?> response = mesaController.criarMesa(mesaRequestDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(mesaTeste, response.getBody());
    }

    @Test
    void criarMesa_QuandoDadosInvalidos_DeveRetornarBadRequest() {
        when(mesaService.criarMesa(any(MesaRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Erro de validação"));

        ResponseEntity<?> response = mesaController.criarMesa(mesaRequestDTO);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void atualizarMesa_QuandoDadosValidos_DeveRetornarMesaAtualizada() {
        when(mesaService.atualizarMesa(anyString(), any(MesaRequestDTO.class))).thenReturn(mesaTeste);

        ResponseEntity<?> response = mesaController.atualizarMesa("1", mesaRequestDTO);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mesaTeste, response.getBody());
    }

    @Test
    void ocuparMesa_QuandoMesaExiste_DeveRetornarMesaOcupada() {
        mesaTeste.setStatus(MesaStatus.OCUPADA);
        when(mesaService.ocuparMesa(anyString())).thenReturn(Optional.of(mesaTeste));

        ResponseEntity<?> response = mesaController.ocuparMesa("M1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mesaTeste, response.getBody());
    }

    @Test
    void ocuparMesa_QuandoMesaNaoExiste_DeveRetornarNotFound() {
        when(mesaService.ocuparMesa(anyString())).thenReturn(Optional.empty());

        ResponseEntity<?> response = mesaController.ocuparMesa("M999");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void liberarMesa_QuandoMesaExiste_DeveRetornarMesaLivre() {
        mesaTeste.setStatus(MesaStatus.LIVRE);
        when(mesaService.liberarMesa(anyString())).thenReturn(Optional.of(mesaTeste));

        ResponseEntity<?> response = mesaController.liberarMesa("M1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mesaTeste, response.getBody());
    }

    @Test
    void liberarMesa_QuandoMesaNaoExiste_DeveRetornarNotFound() {
        when(mesaService.liberarMesa(anyString())).thenReturn(Optional.empty());

        ResponseEntity<?> response = mesaController.liberarMesa("M999");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void deletarMesa_QuandoMesaExiste_DeveRetornarNoContent() {
        when(mesaService.deletarMesa(anyString())).thenReturn(true);

        ResponseEntity<?> response = mesaController.deletarMesa("1");

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    void deletarMesa_QuandoMesaNaoExiste_DeveRetornarNotFound() {
        when(mesaService.deletarMesa(anyString())).thenReturn(false);

        ResponseEntity<?> response = mesaController.deletarMesa("999");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void listarPedidosPorMesa_DeveRetornarListaDePedidos() {
        List<PedidoResponseDTO> pedidos = Arrays.asList(new PedidoResponseDTO());
        when(pedidoService.listarPedidosPorMesa(anyString())).thenReturn(pedidos);

        ResponseEntity<List<PedidoResponseDTO>> response = mesaController.listarPedidosPorMesa("M1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(pedidos, response.getBody());
    }
}
