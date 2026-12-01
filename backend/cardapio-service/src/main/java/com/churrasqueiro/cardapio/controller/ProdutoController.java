package com.churrasqueiro.cardapio.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.churrasqueiro.cardapio.dto.CardapioEstatisticasDTO;
import com.churrasqueiro.cardapio.dto.ProdutoRequestDTO;
import com.churrasqueiro.cardapio.dto.ProdutoResponseDTO;
import com.churrasqueiro.cardapio.dto.ProdutoStatusDTO;
import com.churrasqueiro.cardapio.model.CategoriaProduto;
import com.churrasqueiro.cardapio.service.ProdutoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produtos")
@Tag(name = "Produtos", description = "Cadastro, consulta, estatísticas e gerenciamento de disponibilidade dos produtos do cardápio")

public class ProdutoController {

    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(
            summary = "Listar produtos",
            description = "Retorna todos os produtos do cardápio com filtros opcionais por categoria, disponibilidade e termo de busca."
    )
    @ApiResponse(responseCode = "200", description = "Lista de produtos retornada com sucesso")
    public ResponseEntity<List<ProdutoResponseDTO>> listarTodos(
            @Parameter(description = "Filtrar por categoria do produto") @RequestParam(required = false) CategoriaProduto categoria,
            @Parameter(description = "Filtrar por disponibilidade (true = disponível, false = esgotado)") @RequestParam(required = false) Boolean disponivel,
            @Parameter(description = "Texto para buscar no nome ou descrição do produto", example = "costela") @RequestParam(required = false) String busca) {
        return ResponseEntity.ok(service.listarTodos(categoria, disponivel, busca));
    }

    @GetMapping("/estatisticas")
    @Operation(
            summary = "Obter estatísticas do cardápio",
            description = "Retorna totais de produtos cadastrados, burgers/smashes, itens disponíveis e esgotados."
    )
    @ApiResponse(responseCode = "200", description = "Estatísticas retornadas com sucesso")
    public ResponseEntity<CardapioEstatisticasDTO> obterEstatisticas() {
        return ResponseEntity.ok(service.obterEstatisticas());
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar produto por ID",
            description = "Retorna os detalhes de um produto específico pelo seu identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produto encontrado"),
            @ApiResponse(responseCode = "500", description = "Produto não encontrado")
    })
    public ResponseEntity<ProdutoResponseDTO> buscarPorId(
            @Parameter(description = "ID do produto", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    @Operation(
            summary = "Cadastrar produto",
            description = "Cria um novo produto no cardápio."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Produto cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos na requisição")
    })
    public ResponseEntity<ProdutoResponseDTO> salvar(@Valid @RequestBody ProdutoRequestDTO dto) {
        ProdutoResponseDTO criado = service.salvar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Atualizar produto",
            description = "Atualiza os dados de um produto existente no cardápio."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produto atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos na requisição"),
            @ApiResponse(responseCode = "500", description = "Produto não encontrado")
    })
    public ResponseEntity<ProdutoResponseDTO> atualizar(
            @Parameter(description = "ID do produto", example = "1") @PathVariable Long id,
            @Valid @RequestBody ProdutoRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @PatchMapping("/{id}/status")
    @Operation(
            summary = "Alterar disponibilidade do produto",
            description = "Define explicitamente a disponibilidade informada no corpo ou altera o status atual quando o corpo é omitidi"
    )
    @ApiResponses({
        @ApiResponse (responseCode = "200", description= "Status de disponibilidade atualizado com sucesso"),
        @ApiResponse (responseCode = "500", description = "Produto não encontrado")
    })
    public ResponseEntity<ProdutoResponseDTO> atualizarStatus(
        @Parameter(description = "ID do produto", example = "1") @PathVariable long id,
        @RequestBody (required = false) ProdutoStatusDTO dto) {
            if (dto != null && dto.getDisponivel() != null) {
            return ResponseEntity.ok(service.atualizarStatus(id, dto.getDisponivel()));
        }
        return ResponseEntity.ok(service.alternarStatus(id));
    }

    @DeleteMapping("/{id}")
    @Operation (
            summary = "Remover produto",
            description = "Remove definitivamente um produto do cardápio."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Produto removido com sucesso"),
            @ApiResponse(responseCode = "500", description = "Produto não encontrado")
    })
    public ResponseEntity<Void> deletar(
            @Parameter(description = "ID do produto", example = "1")
            @PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
