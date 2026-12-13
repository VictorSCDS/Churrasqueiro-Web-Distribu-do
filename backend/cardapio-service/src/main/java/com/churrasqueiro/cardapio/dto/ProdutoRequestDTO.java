package com.churrasqueiro.cardapio.dto;

import com.churrasqueiro.cardapio.model.CategoriaProduto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;



import java.math.BigDecimal;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados de entrada para criação ou atualização de um produto do cardápio")
public class ProdutoRequestDTO {

    @NotBlank(message = "O nome do produto é obrigatório")
    @Schema(description = "Nome do produto", example = "Costela Defumada Burger")
    private String nome;

    @NotNull(message = "A categoria do produto é obrigatória")
    @Schema(description = "Categoria do produto no cardápio", example = "burgers")
    private CategoriaProduto categoria;

    @NotNull(message = "O preço é obrigatório")
    @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
    @Schema(description = "Preço unitário em reais", example = "44.90")
    private BigDecimal preco;

    @NotBlank(message = "A descrição do produto é obrigatória")
    @Schema(description = "Descrição detalhada do produto", example = "Pão brioche selado na manteiga de garrafa, blend bovino de 200g e costela desfiada.")
    private String descricao;

    @Schema(description = "URL da imagem do produto", example = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=800")
    private String imagem;

    @Schema(description = "Indica se o produto está disponível para venda", example = "true")
    private Boolean disponivel;

    @Schema(description = "Indica se o produto aparece como destaque no cardápio", example = "true")
    private Boolean destaque;

    @Schema(description = "Tempo estimado de preparo em minutos", example = "15")
    private Integer tempoPreparoMinutos;

}