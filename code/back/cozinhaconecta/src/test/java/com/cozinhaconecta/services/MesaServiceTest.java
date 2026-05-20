package com.cozinhaconecta.services;

import com.cozinhaconecta.dtos.MesaRequestDTO;
import com.cozinhaconecta.models.Mesa;
import com.cozinhaconecta.models.MesaStatus;
import com.cozinhaconecta.repositories.MesaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MesaServiceTest {

    @Mock
    private MesaRepository mesaRepository;

    @InjectMocks
    private MesaService mesaService;

    private Mesa mesaLivre;
    private Mesa mesaOcupada;
    private MesaRequestDTO mesaRequestDTO;

    @BeforeEach
    void setUp() {
        mesaLivre = new Mesa("1", "Mesa 1", MesaStatus.LIVRE, 4);
        mesaLivre.setId("mesa-id-1");

        mesaOcupada = new Mesa("2", "Mesa 2", MesaStatus.OCUPADA, 6);
        mesaOcupada.setId("mesa-id-2");

        mesaRequestDTO = new MesaRequestDTO("3", "Mesa 3", 4, MesaStatus.LIVRE);
    }

    @Test
    @DisplayName("Deve listar todas as mesas")
    void testListarMesas() {
        
        
        List<Mesa> mesas = Arrays.asList(mesaLivre, mesaOcupada);
        when(mesaRepository.findAll()).thenReturn(mesas);

        
        List<Mesa> resultado = mesaService.listarMesas();

        
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(mesaRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Deve listar apenas mesas livres")
    void testListarMesasLivres() {
        
        List<Mesa> mesasLivres = Arrays.asList(mesaLivre);
        when(mesaRepository.findByStatus(MesaStatus.LIVRE)).thenReturn(mesasLivres);

        
        List<Mesa> resultado = mesaService.listarMesasLivres();

        
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(MesaStatus.LIVRE, resultado.get(0).getStatus());
        verify(mesaRepository, times(1)).findByStatus(MesaStatus.LIVRE);
    }

    @Test
    @DisplayName("Deve criar uma mesa com sucesso")
    void testCriarMesaComSucesso() {
        
        Mesa mesaNova = new Mesa("3", "Mesa 3", MesaStatus.LIVRE, 4);
        mesaNova.setId("mesa-id-3");
        when(mesaRepository.save(any(Mesa.class))).thenReturn(mesaNova);

        
        Mesa resultado = mesaService.criarMesa(mesaRequestDTO);

        
        assertNotNull(resultado);
        assertEquals("3", resultado.getNumero());
        assertEquals("Mesa 3", resultado.getNome());
        assertEquals(4, resultado.getCapacidade());
        assertEquals(MesaStatus.LIVRE, resultado.getStatus());
        verify(mesaRepository, times(1)).save(any(Mesa.class));
    }

    @Test
    @DisplayName("Deve criar mesa com status padrão LIVRE quando status não fornecido")
    void testCriarMesaComStatusPadrao() {
        
        MesaRequestDTO dtoSemStatus = new MesaRequestDTO("4", "Mesa 4", 4, null);
        Mesa mesaNova = new Mesa("4", "Mesa 4", MesaStatus.LIVRE, 4);
        when(mesaRepository.save(any(Mesa.class))).thenReturn(mesaNova);

        
        Mesa resultado = mesaService.criarMesa(dtoSemStatus);

        
        assertNotNull(resultado);
        assertEquals(MesaStatus.LIVRE, resultado.getStatus());
        verify(mesaRepository, times(1)).save(any(Mesa.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao criar mesa com número duplicado")
    void testCriarMesaComNumeroDuplicado() {
        
        when(mesaRepository.save(any(Mesa.class))).thenThrow(new DuplicateKeyException("Duplicate key"));

        
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            mesaService.criarMesa(mesaRequestDTO);
        });

        assertTrue(exception.getMessage().contains("Já existe uma mesa com este número"));
        verify(mesaRepository, times(1)).save(any(Mesa.class));
    }

    @Test
    @DisplayName("Deve atualizar mesa com sucesso")
    void testAtualizarMesaComSucesso() {
        
        String mesaId = "mesa-id-1";
        MesaRequestDTO dtoAtualizado = new MesaRequestDTO("1", "Mesa 1 Atualizada", 6, MesaStatus.OCUPADA);

        when(mesaRepository.findById(mesaId)).thenReturn(Optional.of(mesaLivre));
        when(mesaRepository.save(any(Mesa.class))).thenAnswer(invocation -> invocation.getArgument(0));

        
        Mesa resultado = mesaService.atualizarMesa(mesaId, dtoAtualizado);

        
        assertNotNull(resultado);
        assertEquals("Mesa 1 Atualizada", resultado.getNome());
        assertEquals(6, resultado.getCapacidade());
        assertEquals(MesaStatus.OCUPADA, resultado.getStatus());
        verify(mesaRepository, times(1)).findById(mesaId);
        verify(mesaRepository, times(1)).save(any(Mesa.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao atualizar mesa inexistente")
    void testAtualizarMesaInexistente() {
        
        String mesaId = "mesa-inexistente";
        when(mesaRepository.findById(mesaId)).thenReturn(Optional.empty());

        
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            mesaService.atualizarMesa(mesaId, mesaRequestDTO);
        });

        assertTrue(exception.getMessage().contains("não encontrada"));
        verify(mesaRepository, times(1)).findById(mesaId);
        verify(mesaRepository, never()).save(any(Mesa.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao atualizar com número já em uso por outra mesa")
    void testAtualizarMesaComNumeroDuplicado() {
        
        String mesaId = "mesa-id-1";
        MesaRequestDTO dtoComNumeroDuplicado = new MesaRequestDTO("2", "Mesa 1", 4, MesaStatus.LIVRE);

        when(mesaRepository.findById(mesaId)).thenReturn(Optional.of(mesaLivre));
        when(mesaRepository.findByNumero("2")).thenReturn(Optional.of(mesaOcupada));

        
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            mesaService.atualizarMesa(mesaId, dtoComNumeroDuplicado);
        });

        assertTrue(exception.getMessage().contains("já está em uso"));
        verify(mesaRepository, times(1)).findById(mesaId);
        verify(mesaRepository, times(1)).findByNumero("2");
        verify(mesaRepository, never()).save(any(Mesa.class));
    }

    @Test
    @DisplayName("Deve permitir atualizar mesa mantendo o mesmo número")
    void testAtualizarMesaMesmoNumero() {
        
        String mesaId = "mesa-id-1";
        MesaRequestDTO dtoMesmoNumero = new MesaRequestDTO("1", "Mesa 1 Modificada", 8, MesaStatus.LIVRE);

        when(mesaRepository.findById(mesaId)).thenReturn(Optional.of(mesaLivre));
        when(mesaRepository.save(any(Mesa.class))).thenAnswer(invocation -> invocation.getArgument(0));

        
        Mesa resultado = mesaService.atualizarMesa(mesaId, dtoMesmoNumero);

        
        assertNotNull(resultado);
        assertEquals("1", resultado.getNumero());
        assertEquals("Mesa 1 Modificada", resultado.getNome());
        assertEquals(8, resultado.getCapacidade());
        verify(mesaRepository, times(1)).findById(mesaId);
        verify(mesaRepository, times(1)).save(any(Mesa.class));
    }

    @Test
    @DisplayName("Deve buscar mesa por número")
    void testBuscarPorNumero() {
        
        when(mesaRepository.findByNumero("1")).thenReturn(Optional.of(mesaLivre));

        
        Optional<Mesa> resultado = mesaService.buscarPorNumero("1");

        
        assertTrue(resultado.isPresent());
        assertEquals("1", resultado.get().getNumero());
        verify(mesaRepository, times(1)).findByNumero("1");
    }

    @Test
    @DisplayName("Deve retornar vazio ao buscar mesa por número inexistente")
    void testBuscarPorNumeroInexistente() {
        
        when(mesaRepository.findByNumero("999")).thenReturn(Optional.empty());

        
        Optional<Mesa> resultado = mesaService.buscarPorNumero("999");

        
        assertFalse(resultado.isPresent());
        verify(mesaRepository, times(1)).findByNumero("999");
    }

    @Test
    @DisplayName("Deve buscar mesa por ID")
    void testBuscarPorId() {
        
        when(mesaRepository.findById("mesa-id-1")).thenReturn(Optional.of(mesaLivre));

        
        Optional<Mesa> resultado = mesaService.buscarPorId("mesa-id-1");

        
        assertTrue(resultado.isPresent());
        assertEquals("mesa-id-1", resultado.get().getId());
        verify(mesaRepository, times(1)).findById("mesa-id-1");
    }

    @Test
    @DisplayName("Deve atualizar mesa diretamente")
    void testAtualizarMesaDiretamente() {
        
        when(mesaRepository.save(mesaLivre)).thenReturn(mesaLivre);

        
        Mesa resultado = mesaService.atualizarMesa(mesaLivre);

        
        assertNotNull(resultado);
        assertEquals(mesaLivre.getId(), resultado.getId());
        verify(mesaRepository, times(1)).save(mesaLivre);
    }

    @Test
    @DisplayName("Deve alterar status da mesa")
    void testAlterarStatusMesa() {
        
        when(mesaRepository.findByNumero("1")).thenReturn(Optional.of(mesaLivre));
        when(mesaRepository.save(any(Mesa.class))).thenAnswer(invocation -> invocation.getArgument(0));

        
        Optional<Mesa> resultado = mesaService.alterarStatusMesa("1", MesaStatus.OCUPADA);

        
        assertTrue(resultado.isPresent());
        assertEquals(MesaStatus.OCUPADA, resultado.get().getStatus());
        verify(mesaRepository, times(1)).findByNumero("1");
        verify(mesaRepository, times(1)).save(any(Mesa.class));
    }

    @Test
    @DisplayName("Deve retornar vazio ao alterar status de mesa inexistente")
    void testAlterarStatusMesaInexistente() {
        
        when(mesaRepository.findByNumero("999")).thenReturn(Optional.empty());

        
        Optional<Mesa> resultado = mesaService.alterarStatusMesa("999", MesaStatus.OCUPADA);

        
        assertFalse(resultado.isPresent());
        verify(mesaRepository, times(1)).findByNumero("999");
        verify(mesaRepository, never()).save(any(Mesa.class));
    }

    @Test
    @DisplayName("Deve ocupar mesa com sucesso")
    void testOcuparMesa() {
        
        when(mesaRepository.findByNumero("1")).thenReturn(Optional.of(mesaLivre));
        when(mesaRepository.save(any(Mesa.class))).thenAnswer(invocation -> invocation.getArgument(0));

        
        Optional<Mesa> resultado = mesaService.ocuparMesa("1");

        
        assertTrue(resultado.isPresent());
        assertEquals(MesaStatus.OCUPADA, resultado.get().getStatus());
        verify(mesaRepository, times(1)).findByNumero("1");
        verify(mesaRepository, times(1)).save(any(Mesa.class));
    }

    @Test
    @DisplayName("Deve liberar mesa com sucesso")
    void testLiberarMesa() {
        
        when(mesaRepository.findByNumero("2")).thenReturn(Optional.of(mesaOcupada));
        when(mesaRepository.save(any(Mesa.class))).thenAnswer(invocation -> invocation.getArgument(0));

        
        Optional<Mesa> resultado = mesaService.liberarMesa("2");

        
        assertTrue(resultado.isPresent());
        assertEquals(MesaStatus.LIVRE, resultado.get().getStatus());
        verify(mesaRepository, times(1)).findByNumero("2");
        verify(mesaRepository, times(1)).save(any(Mesa.class));
    }

    @Test
    @DisplayName("Deve deletar mesa com sucesso")
    void testDeletarMesaComSucesso() {
        
        when(mesaRepository.existsById("mesa-id-1")).thenReturn(true);
        doNothing().when(mesaRepository).deleteById("mesa-id-1");

        
        boolean resultado = mesaService.deletarMesa("mesa-id-1");

        
        assertTrue(resultado);
        verify(mesaRepository, times(1)).existsById("mesa-id-1");
        verify(mesaRepository, times(1)).deleteById("mesa-id-1");
    }

    @Test
    @DisplayName("Deve retornar false ao deletar mesa inexistente")
    void testDeletarMesaInexistente() {
        
        when(mesaRepository.existsById("mesa-inexistente")).thenReturn(false);

        
        boolean resultado = mesaService.deletarMesa("mesa-inexistente");

        
        assertFalse(resultado);
        verify(mesaRepository, times(1)).existsById("mesa-inexistente");
        verify(mesaRepository, never()).deleteById(anyString());
    }
}
