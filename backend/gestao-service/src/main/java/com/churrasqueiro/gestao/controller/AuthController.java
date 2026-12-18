package com.churrasqueiro.gestao.controller;

import com.churrasqueiro.gestao.dto.LoginRequestDTO;
import com.churrasqueiro.gestao.dto.LoginResponseDTO;
import com.churrasqueiro.gestao.service.FuncionarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.churrasqueiro.gestao.dto.EsqueciSenhaRequestDTO;
import com.churrasqueiro.gestao.dto.RedefinirSenhaRequestDTO;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação", description = "Autenticação de funcionários no sistema")
public class AuthController {

    private final FuncionarioService funcionarioService;

    public AuthController(FuncionarioService funcionarioService) {
        this.funcionarioService = funcionarioService;
    }

    @PostMapping("/login")
    @Operation(
            summary = "Realizar login",
            description = "Autentica um funcionário por e-mail e senha e retorna seus dados e cargo."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login realizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos na requisição"),
            @ApiResponse(responseCode = "500", description = "Credenciais inválidas ou funcionário inativo")
    })
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        LoginResponseDTO resposta = funcionarioService.autenticar(dto);
        return ResponseEntity.ok(resposta);
    }
    @PostMapping("/esqueci-senha")
    @Operation(summary = "Solicitar recuperação de senha", description = "Gera código e publica o evento Kafka.")
    public ResponseEntity<Map<String, String>> esqueciSenha(@Valid @RequestBody EsqueciSenhaRequestDTO dto) {
        funcionarioService.solicitarRecuperacaoSenha(dto);
        return ResponseEntity.ok(Map.of("mensagem", "Solicitação enviada para processamento via Kafka."));
    }

    @PostMapping("/redefinir-senha")
    @Operation(summary = "Redefinir senha", description = "Valida o código recebido e atualiza a senha.")
    public ResponseEntity<Map<String, String>> redefinirSenha(@Valid @RequestBody RedefinirSenhaRequestDTO dto) {
        funcionarioService.redefinirSenha(dto);
        return ResponseEntity.ok(Map.of("mensagem", "Senha redefinida com sucesso."));
    }
}