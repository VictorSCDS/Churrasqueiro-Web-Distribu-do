package com.churrasqueiro.pedidos.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Dados enviados para criar um novo pedido")
public class PedidoRequestDTO {

    @Schema(description = "Identificação ou número da mesa", example = "Mesa 05")
    private String mesa;

    @Schema(description = "Observações gerais do pedido", example = "Sem sal grosso e molho à parte")
    private String observacoes;

    @Schema(description = "Valor total do pedido", example = "129.80")
    private BigDecimal total;

    @Schema(description = "Lista de itens que compõem o pedido")
    private List<ItemPedidoRequestDTO> itens;

    public PedidoRequestDTO() {}

    public String getMesa() { return mesa; }
    public void setMesa(String mesa) { this.mesa = mesa; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public List<ItemPedidoRequestDTO> getItens() { return itens; }
    public void setItens(List<ItemPedidoRequestDTO> itens) { this.itens = itens; }
}