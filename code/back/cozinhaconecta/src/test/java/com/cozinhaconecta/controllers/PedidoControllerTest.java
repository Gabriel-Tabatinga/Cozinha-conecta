package com.cozinhaconecta.controllers;

import com.cozinhaconecta.dtos.PedidoResponseDTO;
import com.cozinhaconecta.infra.SecurityFilter;
import com.cozinhaconecta.models.PedidoStatus;
import com.cozinhaconecta.services.PedidoService;
import com.cozinhaconecta.services.TokenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = PedidoController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = SecurityFilter.class
        )
)
@AutoConfigureMockMvc(addFilters = false)
class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PedidoService pedidoService;

    @MockitoBean
    private TokenService tokenService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveCriarPedidoComSucesso() throws Exception {
        PedidoResponseDTO resposta = new PedidoResponseDTO();
        resposta.setId("123");
        resposta.setNomeCliente("João");
        resposta.setMesa("10");
        resposta.setStatus(PedidoStatus.CRIADO);

        when(pedidoService.criarNovoPedido(any())).thenReturn(resposta);

        String json = objectMapper.writeValueAsString(criarPedidoRequestBody());

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("123"))
                .andExpect(jsonPath("$.nomeCliente").value("João"))
                .andExpect(jsonPath("$.mesa").value("10"))
                .andExpect(jsonPath("$.status").value("CRIADO"));

        verify(pedidoService, times(1)).criarNovoPedido(any());
    }

    @Test
    void deveRetornarHistoricoDePedidos() throws Exception {
        PedidoResponseDTO p1 = new PedidoResponseDTO();
        p1.setId("1");
        p1.setNomeCliente("A");
        p1.setMesa("10");
        p1.setStatus(PedidoStatus.CRIADO);

        PedidoResponseDTO p2 = new PedidoResponseDTO();
        p2.setId("2");
        p2.setNomeCliente("B");
        p2.setMesa("11");
        p2.setStatus(PedidoStatus.EM_PREPARO);

        when(pedidoService.listarPedidos()).thenReturn(List.of(p1, p2));

        mockMvc.perform(get("/api/pedidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[1].id").value("2"));

        verify(pedidoService, times(1)).listarPedidos();
    }

    @Test
    void deveAtualizarStatusPedido() throws Exception {
        PedidoResponseDTO resposta = new PedidoResponseDTO();
        resposta.setId("55");
        resposta.setStatus(PedidoStatus.PRONTO);

        when(pedidoService.atualizarStatus(eq("55"), eq(PedidoStatus.PRONTO))).thenReturn(resposta);

        String json = """
        {"status":"PRONTO"}
        """;

        mockMvc.perform(patch("/api/pedidos/{id}/status", "55")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("55"))
                .andExpect(jsonPath("$.status").value("PRONTO"));

        verify(pedidoService, times(1)).atualizarStatus("55", PedidoStatus.PRONTO);
    }

    @Test
    void deveConfirmarEntrega() throws Exception {
        PedidoResponseDTO resposta = new PedidoResponseDTO();
        resposta.setId("77");
        resposta.setStatus(PedidoStatus.FINALIZADO);
        resposta.setEntregaConfirmada(true);
        resposta.setGarcomEntrega("g1");

        when(pedidoService.confirmarEntrega("77", "g1")).thenReturn(resposta);

        String json = """
        {"garcomId":"g1"}
        """;

        mockMvc.perform(patch("/api/pedidos/{id}/confirmar-entrega", "77")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("77"))
                .andExpect(jsonPath("$.status").value("FINALIZADO"))
                .andExpect(jsonPath("$.entregaConfirmada").value(true))
                .andExpect(jsonPath("$.garcomEntrega").value("g1"));

        verify(pedidoService, times(1)).confirmarEntrega("77", "g1");
    }

    private Map<String, Object> criarPedidoRequestBody() {
        Map<String, Object> body = new HashMap<>();
        body.put("nomeCliente", "João");
        body.put("mesa", "10");

        Map<String, Object> item = new HashMap<>();
        item.put("itemId", "abc123");
        item.put("quantidade", 2);
        item.put("observacao", "Sem sal");
        item.put("modificadores", List.of("extra queijo"));

        body.put("itens", List.of(item));
        return body;
    }
}