package com.churrasqueiro.gestao.dto;

import com.churrasqueiro.gestao.model.Cargo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados enviados para cadastrar ou atualizar um funcionário")
public class FuncionarioRequestDTO {

    @Schema(description = "Nome completo do funcionário", example = "Maria Eduarda")
    @NotBlank(message = "O nome do funcionário é obrigatório")
    private String nome;

    @Schema(description = "E-mail corporativo do funcionário", example = "maria@churrasqueiro.com")
    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "Formato de e-mail inválido")
    private String email;

    @Schema(description = "Senha de acesso do funcionário", example = "Senha@123")
    @NotBlank(message = "A senha é obrigatória")
    @Size(min = 4, message = "A senha deve ter no mínimo 4 caracteres")
    private String senha;

    @Schema(description = "Cargo atribuído ao funcionário", example = "ATENDENTE")
    @NotNull(message = "O cargo é obrigatório (ADMIN, GARCOM, COZINHEIRO)")
    private Cargo cargo;
}
