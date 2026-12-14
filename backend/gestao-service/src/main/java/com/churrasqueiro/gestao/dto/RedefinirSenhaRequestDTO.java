package com.churrasqueiro.gestao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Dados para confirmar o código e definir uma nova senha")
public class RedefinirSenhaRequestDTO {
    
    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "Formato de e-mail inválido")
    @Schema(description = "E-mail do funcionário", example = "admin@hamburgueria.com")
    private String email;

    @NotBlank(message = "O codigo é obrigatório")
    @Schema(description = "Código de 6 digitos gerado na solicitação", example = "482910")
    private String codigo;

    @NotBlank(message = "A nova senha é obrigatória")
    @Size(min = 6, message = "A nova senha tem que ter pelo menos 6 caracteres")
    @Schema(description = "Nova senha de acesso", example = "novaSenha123")
    private String novaSenha;
}
