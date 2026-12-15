package com.churrasqueiro.gestao.dto;

import com.churrasqueiro.gestao.model.Cargo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados retornados após autenticação de funcionário")
public class LoginResponseDTO {

    @Schema(description = "Identificador único do funcionário", example = "1")
    private Long id;

    @Schema(description = "Nome completo do funcionário", example = "Maria Eduarda")
    private String nome;

    @Schema(description = "E-mail corporativo do funcionário", example = "funcionario@churrasqueiro.com")
    private String email;

    @Schema(description = "Cargo do funcionário no sistema", example = "GERENTE")
    private Cargo cargo;

    @Schema(description = "Mensagem informativa sobre o resultado da autenticação", example = "Login realizado com sucesso")
    private String mensagem;

    private String token;

    private String tipo;
}
