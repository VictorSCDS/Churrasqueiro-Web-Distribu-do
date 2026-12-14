package com.churrasqueiro.pedidos.dto;

import com.churrasqueiro.pedidos.model.StatusPedido;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados enviados para atualizar o estado de um pedido")
public class StatusPedidoDTO {

    @Schema(description = "Novo estado do pedido", example = "EM_PREPARO")
    private StatusPedido status;

    public StatusPedidoDTO() {}

    public StatusPedidoDTO(StatusPedido status) {
        this.status = status;
    }

    public StatusPedido getStatus() { return status; }
    public void setStatus(StatusPedido status) { this.status = status; }
}