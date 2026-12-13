package com.churrasqueiro.cardapio.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Payload para atualização do status de disponibilidade de um produto")
public class ProdutoStatusDTO {

    @NotNull(message = "O status de disponibilidade é obrigatório")
    @Schema(description = "Novo status de disponibilidade (true = disponivel, false = esgotado)", example = "false")
    private Boolean disponivel;
}
