package com.churrasqueiro.pedidos.controller;

import com.churrasqueiro.pedidos.dto.PedidoRequestDTO;
import com.churrasqueiro.pedidos.dto.PedidoResponseDTO;
import com.churrasqueiro.pedidos.dto.StatusPedidoDTO;
import com.churrasqueiro.pedidos.model.StatusPedido;
import com.churrasqueiro.pedidos.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Consulta, atualização, cancelamento e gerenciamento de pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(
            summary = "Listar pedidos",
            description = "Retorna para a cozinha todos os pedidos feitos pelos clientes, com filtro opcional por status."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de pedidos retornada com sucesso")
    })
    public ResponseEntity<List<PedidoResponseDTO>> listarTodos(
            @Parameter(description = "Filtro opcional pelo status do pedido")
            @RequestParam(required = false) StatusPedido status) {
        return ResponseEntity.ok(service.listarTodos(status));
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar pedido por ID",
            description = "Busca um pedido específico por meio do seu ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
            @ApiResponse(responseCode = "500", description = "Pedido não encontrado")
    })
    public ResponseEntity<PedidoResponseDTO> buscarPorId(
            @Parameter(description = "ID do pedido", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    @Operation(
            summary = "Criar pedido",
            description = "Cria um novo pedido no sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pedido criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos na requisição")
    })
    public ResponseEntity<PedidoResponseDTO> criar(@RequestBody PedidoRequestDTO dto) {
        PedidoResponseDTO criado = service.criarPedido(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PatchMapping("/{id}/status")
    @Operation(
            summary = "Atualizar status do pedido",
            description = "Atualiza o status de um pedido no sistema via corpo da requisição (DTO) ou parâmetro de query."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status do pedido atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Status não informado ou transição inválida"),
            @ApiResponse(responseCode = "500", description = "Pedido não encontrado")
    })
    public ResponseEntity<PedidoResponseDTO> atualizarStatus(
            @Parameter(description = "ID do pedido", example = "1") @PathVariable Long id,
            @RequestBody(required = false) StatusPedidoDTO dto,
            @Parameter(description = "Novo status do pedido quando enviado via query param")
            @RequestParam(required = false) StatusPedido novoStatus) {
        StatusPedido statusAlvo = (dto != null && dto.getStatus() != null) ? dto.getStatus() : novoStatus;
        if (statusAlvo == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(service.atualizarStatus(id, statusAlvo));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Deletar pedido",
            description = "Remove um pedido do sistema por meio do identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Pedido removido com sucesso"),
            @ApiResponse(responseCode = "500", description = "Pedido não encontrado")
    })
    public ResponseEntity<Void> deletar(
            @Parameter(description = "ID do pedido", example = "1") @PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}