package com.churrasqueiro.pedidos.dto;

import java.math.BigDecimal;

public class PedidosResumoDTO {

    private BigDecimal faturamentoTotal;
    private BigDecimal ticketMedio;
    private long totalPedidos;
    private long pedidosEntregues;
    private long pedidosEmAberto;

    public PedidosResumoDTO() {
    }

    public PedidosResumoDTO(
            BigDecimal faturamentoTotal,
            BigDecimal ticketMedio,
            long totalPedidos,
            long pedidosEntregues,
            long pedidosEmAberto) {
        this.faturamentoTotal = faturamentoTotal;
        this.ticketMedio = ticketMedio;
        this.totalPedidos = totalPedidos;
        this.pedidosEntregues = pedidosEntregues;
        this.pedidosEmAberto = pedidosEmAberto;
    }

    public BigDecimal getFaturamentoTotal() {
        return faturamentoTotal;
    }

    public void setFaturamentoTotal(BigDecimal faturamentoTotal) {
        this.faturamentoTotal = faturamentoTotal;
    }

    public BigDecimal getTicketMedio() {
        return ticketMedio;
    }

    public void setTicketMedio(BigDecimal ticketMedio) {
        this.ticketMedio = ticketMedio;
    }

    public long getTotalPedidos() {
        return totalPedidos;
    }

    public void setTotalPedidos(long totalPedidos) {
        this.totalPedidos = totalPedidos;
    }

    public long getPedidosEntregues() {
        return pedidosEntregues;
    }

    public void setPedidosEntregues(long pedidosEntregues) {
        this.pedidosEntregues = pedidosEntregues;
    }

    public long getPedidosEmAberto() {
        return pedidosEmAberto;
    }

    public void setPedidosEmAberto(long pedidosEmAberto) {
        this.pedidosEmAberto = pedidosEmAberto;
    }
}
