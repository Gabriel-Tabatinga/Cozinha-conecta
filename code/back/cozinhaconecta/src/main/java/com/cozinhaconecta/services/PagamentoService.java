package com.cozinhaconecta.services;

import com.cozinhaconecta.models.*;
import com.cozinhaconecta.repositories.PagamentoRepository;
import com.cozinhaconecta.repositories.PedidoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final PedidoRepository pedidoRepository;
    private final MesaService mesaService;
    private final PedidoService pedidoService;

    public PagamentoService(PagamentoRepository pagamentoRepository,
                            PedidoRepository pedidoRepository,
                            MesaService mesaService,
                            PedidoService pedidoService) {
        this.pagamentoRepository = pagamentoRepository;
        this.pedidoRepository = pedidoRepository;
        this.mesaService = mesaService;
        this.pedidoService = pedidoService;
    }

    public Pagamento fecharMesa(String numeroMesa, String metodoPagamento) {

        // Pega pedidos FINALIZADOS da mesa
        List<Pedido> pedidosFinalizados = pedidoRepository.findByMesaAndStatusIn(
                numeroMesa,
                List.of(PedidoStatus.FINALIZADO)
        );

        // Filtra apenas pedidos que ainda não têm pagamento
        List<Pedido> pedidosParaFechar = pedidosFinalizados.stream()
                .filter(p -> !pagamentoRepository.existsByPedidoId(p.getId()))
                .collect(Collectors.toList());

        if (pedidosParaFechar.isEmpty()) {
            throw new IllegalArgumentException("Nenhum pedido finalizado e pendente de pagamento encontrado para a mesa " + numeroMesa);
        }

        // Calcula o total somente dos pedidos atuais
        BigDecimal totalGeral = pedidosParaFechar.stream()
                .map(pedidoService::calcularTotalPedido)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Cria o pagamento
        Pagamento pagamento = new Pagamento();
        pagamento.setMesa(numeroMesa);
        pagamento.setValorTotal(totalGeral);
        pagamento.setMetodoPagamento(metodoPagamento);
        pagamento.setDataFechamento(LocalDateTime.now());

        pagamentoRepository.save(pagamento);

        // Marca pedidos como pagos (se quiser manter FINALIZADO, pode pular esta linha)
        pedidosParaFechar.forEach(pedidoRepository::save);

        // Libera a mesa
        mesaService.alterarStatusMesa(numeroMesa, MesaStatus.LIVRE);

        return pagamento;
    }

    public Pagamento fecharConta(String pedidoId, String metodoPagamento) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado"));

        BigDecimal total = pedidoService.calcularTotalPedido(pedido);

        Pagamento pagamento = new Pagamento();
        pagamento.setPedidoId(pedidoId);
        pagamento.setValorTotal(total);
        pagamento.setMetodoPagamento(metodoPagamento);
        pagamento.setDataFechamento(LocalDateTime.now());

        pagamentoRepository.save(pagamento);

        pedido.setStatus(PedidoStatus.FINALIZADO);
        pedidoRepository.save(pedido);

        mesaService.alterarStatusMesa(pedido.getMesa(), MesaStatus.LIVRE);

        return pagamento;
    }
}
