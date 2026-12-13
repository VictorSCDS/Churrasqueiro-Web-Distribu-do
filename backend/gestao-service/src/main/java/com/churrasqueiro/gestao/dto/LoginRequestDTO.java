package com.churrasqueiro.gestao.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados enviados na requisição de login de funcionário")
public class LoginRequestDTO {

    @Schema(description = "E-mail do funcionário cadastrado no sistema", example = "funcionario@churrasqueiro.com")
    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "Formato de e-mail inválido")
    private String email;

    @Schema(description = "Senha de acesso do funcionário", example = "Senha@123")
    @NotBlank(message = "A senha é obrigatória")
    private String senha;
}
