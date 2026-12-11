package com.churrasqueiro.cardapio.dto;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Resumo estatístico dos produtos cadastrados no cardápio")
public class CardapioEstatisticasDTO {

    @Schema(description = "Total de produtos cadastrados", example = "10")
    private long total;

    @Schema(description = "Total de produtos na categoria burguer", example = "4")
    private long burgers;

    @Schema(description = "Quantidade de produtos disponiveis no cardápio para venda.", example = "5")
    private long disponiveis;

    @Schema(description = "Quantidade de produtos temporariamente indisponivel do cardápio para vendas", example = "1")
    private long esgotados;
}
