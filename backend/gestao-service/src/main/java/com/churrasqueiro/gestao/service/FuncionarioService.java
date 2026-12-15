package com.churrasqueiro.gestao.service;

import com.churrasqueiro.gestao.client.SecurityClient;
import com.churrasqueiro.gestao.dto.*;
import com.churrasqueiro.gestao.model.Funcionario;
import com.churrasqueiro.gestao.repository.FuncionarioRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FuncionarioService {

    private final FuncionarioRepository repository;
    private final PasswordHashService passwordHashService;
    private final SecurityClient securityClient;

    public FuncionarioService(
            FuncionarioRepository repository,
            PasswordHashService passwordHashService,
            SecurityClient securityClient
    ) {
        this.repository = repository;
        this.passwordHashService = passwordHashService;
        this.securityClient = securityClient;
    }

    @Cacheable(value = "funcionarios", key = "'todos'")
    @Transactional(readOnly = true)
    public List<FuncionarioResponseDTO> listarTodos() {
        return repository.findAll().stream()
                .map(FuncionarioResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "funcionario-por-id", key = "#id")
    @Transactional(readOnly = true)
    public FuncionarioResponseDTO buscarPorId(Long id) {
        Funcionario funcionario = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado com o ID: " + id));
        return FuncionarioResponseDTO.fromEntity(funcionario);
    }

    @CacheEvict(value = "funcionarios", allEntries = true)
    @Transactional
    public FuncionarioResponseDTO salvar(FuncionarioRequestDTO dto) {
        if (repository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Já existe um funcionário cadastrado com o e-mail: " + dto.getEmail());
        }

        Funcionario funcionario = Funcionario.builder()
                .nome(dto.getNome())
                .email(dto.getEmail())
                .senha(passwordHashService.hashPassword(dto.getSenha()))
                .cargo(dto.getCargo())
                .ativo(true)
                .build();

        Funcionario salvo = repository.save(funcionario);
        return FuncionarioResponseDTO.fromEntity(salvo);
    }

    @Caching(evict = {
            @CacheEvict(value = "funcionarios", allEntries = true),
            @CacheEvict(value = "funcionario-por-id", key = "#id")
    })
    @Transactional
    public FuncionarioResponseDTO atualizar(Long id, FuncionarioRequestDTO dto) {
        Funcionario funcionario = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado com o ID: " + id));

        if (!funcionario.getEmail().equalsIgnoreCase(dto.getEmail()) && repository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Já existe outro funcionário cadastrado com o e-mail: " + dto.getEmail());
        }

        funcionario.setNome(dto.getNome());
        funcionario.setEmail(dto.getEmail());
        funcionario.setCargo(dto.getCargo());
        if (dto.getSenha() != null && !dto.getSenha().isBlank()) {
            funcionario.setSenha(passwordHashService.hashPassword(dto.getSenha()));
        }

        Funcionario atualizado = repository.save(funcionario);
        return FuncionarioResponseDTO.fromEntity(atualizado);
    }

    @Caching(evict = {
            @CacheEvict(value = "funcionarios", allEntries = true),
            @CacheEvict(value = "funcionario-por-id", key = "#id")
    })
    @Transactional
    public void deletar(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Funcionário não encontrado com o ID: " + id);
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public LoginResponseDTO autenticar(LoginRequestDTO dto) {
        Funcionario funcionario = repository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("Credenciais inválidas: e-mail não encontrado."));

        if (!passwordHashService.isPasswordCorrect(dto.getSenha(), funcionario.getSenha())) {
            throw new RuntimeException("Credenciais inválidas: senha incorreta.");
        }

        if (Boolean.FALSE.equals(funcionario.getAtivo())) {
            throw new RuntimeException("Este funcionário está inativo no sistema.");
        }

        TokenResponseDTO tokenResponse = securityClient.gerarToken(
                new TokenRequestDTO(
                        funcionario.getId(),
                        funcionario.getNome(),
                        funcionario.getEmail(),
                        funcionario.getCargo().name()
                )
        );

        return LoginResponseDTO.builder()
                .id(funcionario.getId())
                .nome(funcionario.getNome())
                .email(funcionario.getEmail())
                .cargo(funcionario.getCargo())
                .token(tokenResponse.token())
                .tipo(tokenResponse.tipo())
                .mensagem("Login realizado com sucesso!")
                .build();
    }
}