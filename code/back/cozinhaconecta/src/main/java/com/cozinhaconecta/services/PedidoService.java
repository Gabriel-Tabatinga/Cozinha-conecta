package com.cozinhaconecta.services;

import com.cozinhaconecta.dtos.PedidoRequestDTO;
import com.cozinhaconecta.dtos.PedidoResponseDTO;
import com.cozinhaconecta.handlers.ResourceNotFoundException;
import com.cozinhaconecta.models.ItemCardapio;
import com.cozinhaconecta.models.Pedido;
import com.cozinhaconecta.models.PedidoStatus;
import com.cozinhaconecta.repositories.PedidoRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;
import java.math.BigDecimal;
@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final MesaService mesaService;
    private final SimpMessagingTemplate messagingTemplate;
    private final CardapioService cardapioService;
    private final NotificacaoService notificacaoService;

    @Autowired
    public PedidoService(PedidoRepository pedidoRepository,
                         MesaService mesaService,
                         SimpMessagingTemplate messagingTemplate,
                         CardapioService cardapioService,
                         NotificacaoService notificacaoService) {
        this.pedidoRepository = pedidoRepository;
        this.mesaService = mesaService;
        this.messagingTemplate = messagingTemplate;
        this.cardapioService = cardapioService;
        this.notificacaoService = notificacaoService;
    }

    public PedidoResponseDTO criarNovoPedido(@Valid PedidoRequestDTO pedidoDTO) {
        Pedido pedido = new Pedido();
        pedido.setNomeCliente(pedidoDTO.getNomeCliente());
        pedido.setMesa(pedidoDTO.getMesa());
        pedido.setDataHora(LocalDateTime.now());
        pedido.setStatus(PedidoStatus.CRIADO);


        if (pedido.getHistoricoDeTrocaDeStatus() == null) {
            pedido.setHistoricoDeTrocaDeStatus(new HashMap<>());
        }


        pedido.getHistoricoDeTrocaDeStatus().put(PedidoStatus.CRIADO.toString(), LocalDateTime.now());

        if (pedidoDTO.getItens() != null) {
            List<Pedido.ItemPedido> itensDoPedido = pedidoDTO.getItens().stream()
                    .map(itemRequest -> {
                        ItemCardapio itemCardapio = cardapioService.buscarPorId(itemRequest.getItemId())
                                .orElseThrow(() -> new ResourceNotFoundException("Item não encontrado no cardápio com o ID: " + itemRequest.getItemId()));

                        Pedido.ItemPedido item = new Pedido.ItemPedido();
                        item.setNome(itemCardapio.getNome());
                        item.setQuantidade(itemRequest.getQuantidade());
                        item.setObservacao(itemRequest.getObservacao());
                        item.setModificadores(itemRequest.getModificadores());
                        return item;
                    }).collect(Collectors.toList());
            pedido.setItens(itensDoPedido);
        } else {
            pedido.setItens(List.of());
        }

        Pedido pedidoSalvo = pedidoRepository.save(pedido);

        if (pedido.getMesa() != null && !pedido.getMesa().isEmpty()) {
            mesaService.ocuparMesa(pedido.getMesa())
                    .orElseThrow(() -> new IllegalArgumentException("Mesa não encontrada: " + pedido.getMesa()));
        }

        PedidoResponseDTO responseDTO = toResponseDTO(pedidoSalvo);
        messagingTemplate.convertAndSend("/topic/cozinha", responseDTO);


        notificacaoService.notificarNovoPedido(
            null,
            "Novo pedido #" + pedidoSalvo.getId() + " - Mesa: " + pedidoSalvo.getMesa()
        );

        return responseDTO;
    }


    public List<PedidoResponseDTO> listarPedidos() {
        List<Pedido> pedidos = pedidoRepository.findAllByOrderByDataHoraDesc();
        return pedidos.stream().map(this::toResponseDTO).toList();
    }

    public List<PedidoResponseDTO> listarPedidosPorMesa(String numeroMesa) {
        List<Pedido> pedidos = pedidoRepository.findByMesaOrderByDataHoraDesc(numeroMesa);
        return pedidos.stream().map(this::toResponseDTO).toList();
    }

    private PedidoResponseDTO toResponseDTO(Pedido pedido) {
        PedidoResponseDTO dto = new PedidoResponseDTO();
        dto.setId(pedido.getId());
        dto.setNomeCliente(pedido.getNomeCliente());
        dto.setMesa(pedido.getMesa());

        List<Pedido.ItemPedido> itens = pedido.getItens() != null ? pedido.getItens() : List.of();

        dto.setItens(itens.stream()
                .map(i -> {
                    PedidoResponseDTO.ItemDTO itemDto = new PedidoResponseDTO.ItemDTO();
                    itemDto.setNome(i.getNome());
                    itemDto.setQuantidade(i.getQuantidade());
                    itemDto.setObservacao(i.getObservacao());
                    itemDto.setModificadores(i.getModificadores()); 
                    return itemDto;
                }).toList());

        dto.setStatus(pedido.getStatus());
        dto.setDataHora(pedido.getDataHora());
        dto.setHistoricoDeTrocaDeStatus(pedido.getHistoricoDeTrocaDeStatus());
        dto.setTempoDePreparo(pedido.getTempoDePreparo());
        dto.setEntregaConfirmada(pedido.isEntregaConfirmada());
        dto.setGarcomEntrega(pedido.getGarcomEntrega());

        return dto;
    }

    public PedidoResponseDTO atualizarStatus(String pedidoId, PedidoStatus novoStatus) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado com o ID: " + pedidoId));


        PedidoStatus statusAnterior = pedido.getStatus();
        pedido.setStatus(novoStatus);

        if (pedido.getHistoricoDeTrocaDeStatus() == null) {
            pedido.setHistoricoDeTrocaDeStatus(new HashMap<>());
        }

        LocalDateTime agora = LocalDateTime.now();
        pedido.getHistoricoDeTrocaDeStatus().put(novoStatus.toString(), agora);

        if (statusAnterior == PedidoStatus.EM_PREPARO && novoStatus == PedidoStatus.PRONTO) {
            LocalDateTime inicioPreparo = pedido.getHistoricoDeTrocaDeStatus().get(PedidoStatus.EM_PREPARO.toString());
            if (inicioPreparo != null) {
                Duration duracao = Duration.between(inicioPreparo, agora);
                pedido.setTempoDePreparo(duracao.getSeconds());
            }
        }

        Pedido pedidoAtualizado = pedidoRepository.save(pedido);

        PedidoResponseDTO responseDTO = toResponseDTO(pedidoAtualizado);

        messagingTemplate.convertAndSend("/topic/cozinha", responseDTO);


        String mensagemNotificacao = String.format(
            "Pedido #%s atualizado para %s - Mesa: %s",
            pedidoAtualizado.getId(),
            novoStatus,
            pedidoAtualizado.getMesa()
        );
        notificacaoService.notificarNovoPedido(null, mensagemNotificacao);

        return responseDTO;
    }


    public PedidoResponseDTO confirmarEntrega(String pedidoId, String garcomId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado com o ID: " + pedidoId));
        if (pedido.getStatus() != PedidoStatus.PRONTO) {
            throw new IllegalStateException("Não é possível confirmar entrega de um pedido que não está PRONTO. Status atual: " + pedido.getStatus());
        }

        pedido.setEntregaConfirmada(true);
        pedido.setGarcomEntrega(garcomId);

        pedido.setStatus(PedidoStatus.FINALIZADO);

        if (pedido.getHistoricoDeTrocaDeStatus() == null) {
            pedido.setHistoricoDeTrocaDeStatus(new HashMap<>());
        }
        pedido.getHistoricoDeTrocaDeStatus().put(PedidoStatus.FINALIZADO.toString(), LocalDateTime.now());
        Pedido pedidoAtualizado = pedidoRepository.save(pedido);

        PedidoResponseDTO responseDTO = toResponseDTO(pedidoAtualizado);
        messagingTemplate.convertAndSend("/topic/cozinha", responseDTO);

        return responseDTO;
    }
    public BigDecimal buscarPrecoItem(Pedido.ItemPedido item) {
        return cardapioService.buscarPorNome(item.getNome())
                .orElseThrow(() -> new ResourceNotFoundException("Item não encontrado: " + item.getNome()))
                .getPreco();
    }

    public BigDecimal calcularTotalPedido(Pedido pedido) {
        BigDecimal total = BigDecimal.ZERO;

        for (Pedido.ItemPedido item : pedido.getItens()) {
            ItemCardapio itemCardapio = cardapioService.buscarPorNome(item.getNome())
                    .orElseThrow(() -> new ResourceNotFoundException("Item não encontrado: " + item.getNome()));

            BigDecimal subtotal = itemCardapio.getPreco().multiply(BigDecimal.valueOf(item.getQuantidade()));
            total = total.add(subtotal);
        }
        return total;
    }

}