package com.churrasqueiro.pedidos.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Dados de um item incluído na criação de um pedido")
public class ItemPedidoRequestDTO {

    @Schema(description = "Nome do item do pedido", example = "Picanha na Brasa")
    private String nome;

    @Schema(description = "Quantidade solicitada do item", example = "2")
    private Integer quantidade;

    @Schema(description = "Preço unitário do item", example = "64.90")
    private BigDecimal preco;

    public ItemPedidoRequestDTO() {}

    public ItemPedidoRequestDTO(String nome, Integer quantidade, BigDecimal preco) {
        this.nome = nome;
        this.quantidade = quantidade;
        this.preco = preco;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }

    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }
}