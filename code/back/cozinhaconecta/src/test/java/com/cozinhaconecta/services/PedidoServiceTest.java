package com.cozinhaconecta.services;

import com.cozinhaconecta.dtos.PedidoResponseDTO;
import com.cozinhaconecta.handlers.ResourceNotFoundException;
import com.cozinhaconecta.models.ItemCardapio;
import com.cozinhaconecta.models.Pedido;
import com.cozinhaconecta.models.PedidoStatus;
import com.cozinhaconecta.repositories.PedidoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private MesaService mesaService;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Mock
    private CardapioService cardapioService;

    @Mock
    private NotificacaoService notificacaoService;

    @InjectMocks
    private PedidoService pedidoService;

    @Test
    void atualizarStatus_emPreparoParaPronto_deveCalcularTempoDePreparo() {
        // Arrange
        String pedidoId = "p1";
        Pedido pedido = new Pedido();
        pedido.setStatus(PedidoStatus.EM_PREPARO);
        Map<String, LocalDateTime> hist = new HashMap<>();
        LocalDateTime inicioPreparo = LocalDateTime.now().minusSeconds(90);
        hist.put(PedidoStatus.EM_PREPARO.toString(), inicioPreparo);
        pedido.setHistoricoDeTrocaDeStatus(hist);

        when(pedidoRepository.findById(pedidoId)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        PedidoResponseDTO resp = pedidoService.atualizarStatus(pedidoId, PedidoStatus.PRONTO);

        // Assert
        assertEquals(PedidoStatus.PRONTO, resp.getStatus());
        assertNotNull(resp.getTempoDePreparo());
        // Aceita variação de tempo do teste
        assertTrue(resp.getTempoDePreparo() >= 60 && resp.getTempoDePreparo() <= 120);

        verify(messagingTemplate, times(1)).convertAndSend(eq("/topic/cozinha"), any(PedidoResponseDTO.class));
        verify(notificacaoService, times(1)).notificarNovoPedido(isNull(), contains("atualizado"));
    }

    @Test
    void confirmarEntrega_quandoPronto_deveFinalizarEConfirmar() {
        // Arrange
        String pedidoId = "p2";
        Pedido pedido = new Pedido();
        pedido.setStatus(PedidoStatus.PRONTO);
        pedido.setHistoricoDeTrocaDeStatus(new HashMap<>());

        when(pedidoRepository.findById(pedidoId)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        PedidoResponseDTO resp = pedidoService.confirmarEntrega(pedidoId, "garcom-001");

        // Assert
        assertEquals(PedidoStatus.FINALIZADO, resp.getStatus());
        assertTrue(resp.isEntregaConfirmada());
        assertEquals("garcom-001", resp.getGarcomEntrega());
        assertTrue(resp.getHistoricoDeTrocaDeStatus().containsKey(PedidoStatus.FINALIZADO.toString()));

        verify(messagingTemplate, times(1)).convertAndSend(eq("/topic/cozinha"), any(PedidoResponseDTO.class));
    }

    @Test
    void confirmarEntrega_statusInvalido_deveLancarExcecao() {
        // Arrange
        String pedidoId = "p3";
        Pedido pedido = new Pedido();
        pedido.setStatus(PedidoStatus.EM_PREPARO);

        when(pedidoRepository.findById(pedidoId)).thenReturn(Optional.of(pedido));

        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> pedidoService.confirmarEntrega(pedidoId, "g1"));
        assertTrue(ex.getMessage().contains("não está PRONTO"));
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void buscarPrecoItem_deveRetornarPreco() {
        // Arrange
        Pedido.ItemPedido itemPedido = new Pedido.ItemPedido();
        itemPedido.setNome("Burger");

        ItemCardapio card = new ItemCardapio();
        card.setNome("Burger");
        card.setPreco(new BigDecimal("27.90"));

        when(cardapioService.buscarPorNome("Burger")).thenReturn(Optional.of(card));

        // Act
        BigDecimal preco = pedidoService.buscarPrecoItem(itemPedido);

        // Assert
        assertEquals(new BigDecimal("27.90"), preco);
    }

    @Test
    void buscarPrecoItem_itemInexistente_deveLancarResourceNotFound() {
        // Arrange
        Pedido.ItemPedido itemPedido = new Pedido.ItemPedido();
        itemPedido.setNome("Inexistente");

        when(cardapioService.buscarPorNome("Inexistente")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> pedidoService.buscarPrecoItem(itemPedido));
    }

    @Test
    void calcularTotalPedido_deveSomarPrecosPorQuantidade() {
        // Arrange
        Pedido pedido = new Pedido();

        Pedido.ItemPedido i1 = new Pedido.ItemPedido();
        i1.setNome("Burger");
        i1.setQuantidade(2);

        Pedido.ItemPedido i2 = new Pedido.ItemPedido();
        i2.setNome("Soda");
        i2.setQuantidade(3);

        pedido.setItens(List.of(i1, i2));

        ItemCardapio burger = new ItemCardapio();
        burger.setNome("Burger");
        burger.setPreco(new BigDecimal("20.00"));

        ItemCardapio soda = new ItemCardapio();
        soda.setNome("Soda");
        soda.setPreco(new BigDecimal("5.00"));

        when(cardapioService.buscarPorNome("Burger")).thenReturn(Optional.of(burger));
        when(cardapioService.buscarPorNome("Soda")).thenReturn(Optional.of(soda));

        // Act
        BigDecimal total = pedidoService.calcularTotalPedido(pedido);

        // Assert
        assertEquals(new BigDecimal("55.00"), total); // 2*20 + 3*5 = 55
    }

    @Test
    void listarPedidos_deveRetornarDTOsOrdenados() {
        // Arrange
        Pedido p1 = new Pedido();
        p1.setNomeCliente("A");
        p1.setMesa("10");
        p1.setStatus(PedidoStatus.CRIADO);

        Pedido p2 = new Pedido();
        p2.setNomeCliente("B");
        p2.setMesa("11");
        p2.setStatus(PedidoStatus.EM_PREPARO);

        when(pedidoRepository.findAllByOrderByDataHoraDesc()).thenReturn(List.of(p1, p2));

        // Act
        var lista = pedidoService.listarPedidos();

        // Assert
        assertEquals(2, lista.size());
        assertEquals("A", lista.get(0).getNomeCliente());
        assertEquals("B", lista.get(1).getNomeCliente());
    }

    @Test
    void listarPedidosPorMesa_deveFiltrarPorMesa() {
        // Arrange
        Pedido p1 = new Pedido();
        p1.setNomeCliente("C");
        p1.setMesa("10");

        when(pedidoRepository.findByMesaOrderByDataHoraDesc("10")).thenReturn(List.of(p1));

        // Act
        var lista = pedidoService.listarPedidosPorMesa("10");

        // Assert
        assertEquals(1, lista.size());
        assertEquals("10", lista.get(0).getMesa());
    }
}