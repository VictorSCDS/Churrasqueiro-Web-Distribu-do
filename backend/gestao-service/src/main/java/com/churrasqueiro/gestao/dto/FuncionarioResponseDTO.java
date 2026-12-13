package com.churrasqueiro.gestao.dto;

import com.churrasqueiro.gestao.model.Cargo;
import com.churrasqueiro.gestao.model.Funcionario;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados retornados na consulta ou cadastro de funcionário")
public class FuncionarioResponseDTO {

    @Schema(description = "Identificador único do funcionário", example = "1")
    private Long id;

    @Schema(description = "Nome completo do funcionário", example = "Maria Oliveira")
    private String nome;

    @Schema(description = "E-mail corporativo do funcionário", example = "maria@churrasqueiro.com")
    private String email;

    @Schema(description = "Cargo do funcionário no sistema", example = "ATENDENTE")
    private Cargo cargo;

    @Schema(description = "Indica se o funcionário está ativo no sistema", example = "true")
    private Boolean ativo;

    @Schema(description = "Data e hora de criação do cadastro do funcionário", example = "2026-12-13T15:30:00")
    private LocalDateTime criadoEm;

    public static FuncionarioResponseDTO fromEntity(Funcionario f) {
        return FuncionarioResponseDTO.builder()
                .id(f.getId())
                .nome(f.getNome())
                .email(f.getEmail())
                .cargo(f.getCargo())
                .ativo(f.getAtivo())
                .criadoEm(f.getCriadoEm())
                .build();
    }
}
