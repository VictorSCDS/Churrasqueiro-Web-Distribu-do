package com.churrasqueiro.cardapio.dto;

import com.churrasqueiro.cardapio.model.CategoriaProduto;
import com.churrasqueiro.cardapio.model.Produto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Representação completa de um produto do cardápio")
public class ProdutoResponseDTO {

    @Schema(description = "Numeração de indicação do produto", example = "1")
    private Long id;

    @Schema(description = "Nome do produto", example = "Costela")
    private String nome;

    @Schema(description = "Categoria do produto no cardápio", example = "burgers")
    private CategoriaProduto categoria;

    @Schema(description = "Preço unitário em reais", example = "44.90")
    private BigDecimal preco;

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

    @Schema(description = "Indica data e horario que o produto foi criado")
    private LocalDateTime criadoEm;

    @Schema(description = "Indica a data e horario que o produto foi atualizado")
    private LocalDateTime atualizadoEm;

    public static ProdutoResponseDTO fromEntity(Produto p) {
        if (p == null) return null;
        return ProdutoResponseDTO.builder()
                .id(p.getId())
                .nome(p.getNome())
                .categoria(p.getCategoria())
                .preco(p.getPreco())
                .descricao(p.getDescricao())
                .imagem(p.getImagem())
                .disponivel(p.getDisponivel())
                .destaque(p.getDestaque())
                .tempoPreparoMinutos(p.getTempoPreparoMinutos())
                .criadoEm(p.getCriadoEm())
                .atualizadoEm(p.getAtualizadoEm())
                .build();
    }
}
