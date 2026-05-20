package com.cozinhaconecta.controllers;

import com.cozinhaconecta.dtos.ItemPedidoPreviewDTO;
import com.cozinhaconecta.dtos.MetodoPagamentoDTO;
import com.cozinhaconecta.dtos.PagamentoPreviewDTO;
import com.cozinhaconecta.models.Pedido;
import com.cozinhaconecta.models.PedidoStatus;
import com.cozinhaconecta.models.Pagamento;
import com.cozinhaconecta.services.PagamentoService;
import com.cozinhaconecta.repositories.PedidoRepository;
import com.cozinhaconecta.services.PedidoService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/pagamentos")
public class PagamentoController {

    private final PagamentoService pagamentoService;
    private final PedidoRepository pedidoRepository;
    private final PedidoService pedidoService;

    public PagamentoController(PagamentoService pagamentoService,
                               PedidoRepository pedidoRepository,
                               PedidoService pedidoService) {
        this.pagamentoService = pagamentoService;
        this.pedidoRepository = pedidoRepository;
        this.pedidoService = pedidoService;
    }

    // Endpoint existente: fechar todos os pedidos de uma mesa
    @PostMapping("/fechar-mesa/{mesaId}")
    public Pagamento fecharMesa(@PathVariable String mesaId,
                                @RequestBody MetodoPagamentoDTO pagamentoDTO) {
        String metodoPagamento = pagamentoDTO.getMetodoPagamento();

        // Fecha a mesa via serviço
        Pagamento pagamento = pagamentoService.fecharMesa(mesaId, metodoPagamento);

        // Marca todos os pedidos FINALIZADOS dessa mesa como pagos
        List<Pedido> pedidos = pedidoRepository.findByMesaAndStatusIn(
                mesaId,
                List.of(PedidoStatus.FINALIZADO)
        );
        for (Pedido pedido : pedidos) {
            pedido.setPago(true);
            pedidoRepository.save(pedido);
        }

        return pagamento;
    }

    // Endpoint atualizado: calcular total e itens da mesa sem fechar
    @PostMapping("/calcular-mesa/{mesaId}")
    public PagamentoPreviewDTO calcularMesa(@PathVariable String mesaId) {
        // Buscar apenas pedidos FINALIZADOS e não pagos
        List<Pedido> pedidos = pedidoRepository.findByMesaAndStatusIn(
                mesaId,
                List.of(PedidoStatus.FINALIZADO)
        );
        pedidos.removeIf(Pedido::isPago); // remove pedidos já pagos

        if (pedidos.isEmpty()) {
            throw new IllegalArgumentException(
                    "Esta mesa ainda não possui pedidos finalizados para fechar."
            );
        }

        List<ItemPedidoPreviewDTO> itensPreview = new ArrayList<>();
        BigDecimal totalGeral = BigDecimal.ZERO;

        for (Pedido pedido : pedidos) {
            // Soma total do pedido
            BigDecimal totalPedido = pedidoService.calcularTotalPedido(pedido);
            totalGeral = totalGeral.add(totalPedido);

            // Adiciona itens com quantidade e valor unitário
            for (Pedido.ItemPedido item : pedido.getItens()) {
                BigDecimal valorItem = pedidoService.buscarPrecoItem(item); // pega preço unitário
                itensPreview.add(new ItemPedidoPreviewDTO(item.getNome(), item.getQuantidade(), valorItem));
            }
        }

        return new PagamentoPreviewDTO(totalGeral, itensPreview);
    }
}
