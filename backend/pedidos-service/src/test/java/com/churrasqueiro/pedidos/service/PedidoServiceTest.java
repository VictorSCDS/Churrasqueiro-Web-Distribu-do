package com.churrasqueiro.pedidos.service;

import com.churrasqueiro.pedidos.dto.ItemPedidoRequestDTO;
import com.churrasqueiro.pedidos.dto.PedidoRequestDTO;
import com.churrasqueiro.pedidos.dto.PedidoResponseDTO;
import com.churrasqueiro.pedidos.model.FormaPagamento;
import com.churrasqueiro.pedidos.model.Pedido;
import com.churrasqueiro.pedidos.model.StatusPagamento;
import com.churrasqueiro.pedidos.model.StatusPedido;
import com.churrasqueiro.pedidos.repository.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PedidoServiceTest {

    private PedidoRepository repository;
    private PedidoService service;

    @BeforeEach
    void setUp() {
        repository = mock(PedidoRepository.class);
        service = new PedidoService(repository);
    }

    @Test
    void deveRejeitarPedidoSemItens() {
        PedidoRequestDTO dto = new PedidoRequestDTO();
        dto.setMesa("Mesa 02");
        dto.setItens(List.of());

        assertThrows(IllegalArgumentException.class, () -> service.criarPedido(dto));
        verify(repository, never()).save(any());
    }

    @Test
    void deveCalcularTotalNoBackendIgnorandoValorDoCliente() {
        ItemPedidoRequestDTO item = new ItemPedidoRequestDTO();
        item.setNome("Picanha Burger");
        item.setQuantidade(2);
        item.setPreco(new BigDecimal("40.00"));

        PedidoRequestDTO dto = new PedidoRequestDTO();
        dto.setMesa("Mesa 05");
        dto.setTotal(new BigDecimal("1.00"));
        dto.setItens(List.of(item));

        when(repository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        PedidoResponseDTO salvo = service.criarPedido(dto);

        assertEquals(new BigDecimal("80.00"), salvo.getTotal());
        assertEquals(StatusPedido.RECEBIDO, salvo.getStatus());
    }

    @Test
    void deveImpedirAlteracaoDePedidoJaEntregue() {
        Pedido pedido = new Pedido();
        pedido.setId(10L);
        pedido.setStatus(StatusPedido.ENTREGUE);

        when(repository.findById(10L)).thenReturn(Optional.of(pedido));

        assertThrows(IllegalStateException.class, () -> service.atualizarStatus(10L, StatusPedido.RECEBIDO));
    }

    @Test
    void deveCalcularResumoDeFaturamentoETicketMedio() {
        Pedido p1 = new Pedido();
        p1.setStatus(StatusPedido.ENTREGUE);
        p1.setTotal(new BigDecimal("100.00"));

        Pedido p2 = new Pedido();
        p2.setStatus(StatusPedido.RECEBIDO);
        p2.setTotal(new BigDecimal("50.00"));

        when(repository.findAll()).thenReturn(List.of(p1, p2));

        var resumo = service.obterResumo();

        assertEquals(new BigDecimal("150.00"), resumo.getFaturamentoTotal());
        assertEquals(new BigDecimal("75.00"), resumo.getTicketMedio());
        assertEquals(2, resumo.getTotalPedidos());
        assertEquals(1, resumo.getPedidosEntregues());
        assertEquals(1, resumo.getPedidosEmAberto());
    }

    @Test
    void deveDefinirStatusPagamentoConformeFormaEConfirmarPagamento() {
        ItemPedidoRequestDTO item = new ItemPedidoRequestDTO();
        item.setNome("Costela Burger");
        item.setQuantidade(1);
        item.setPreco(new BigDecimal("45.00"));

        PedidoRequestDTO dtoPix = new PedidoRequestDTO();
        dtoPix.setMesa("Mesa 01");
        dtoPix.setFormaPagamento(FormaPagamento.PIX);
        dtoPix.setItens(List.of(item));

        PedidoRequestDTO dtoCredito = new PedidoRequestDTO();
        dtoCredito.setMesa("Mesa 02");
        dtoCredito.setFormaPagamento(FormaPagamento.CREDITO);
        dtoCredito.setItens(List.of(item));

        when(repository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        PedidoResponseDTO salvoPix = service.criarPedido(dtoPix);
        PedidoResponseDTO salvoCredito = service.criarPedido(dtoCredito);

        assertEquals(FormaPagamento.PIX, salvoPix.getFormaPagamento());
        assertEquals(StatusPagamento.PENDENTE, salvoPix.getStatusPagamento());
        assertEquals(FormaPagamento.CREDITO, salvoCredito.getFormaPagamento());
        assertEquals(StatusPagamento.PAGO, salvoCredito.getStatusPagamento());

        Pedido pedidoPendente = new Pedido();
        pedidoPendente.setId(5L);
        pedidoPendente.setFormaPagamento(FormaPagamento.PIX);
        pedidoPendente.setStatusPagamento(StatusPagamento.PENDENTE);

        when(repository.findById(5L)).thenReturn(Optional.of(pedidoPendente));

        PedidoResponseDTO confirmado = service.confirmarPagamento(5L);
        assertEquals(StatusPagamento.PAGO, confirmado.getStatusPagamento());
    }
}
