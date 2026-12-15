package com.churrasqueiro.pedidos.service;

import com.churrasqueiro.pedidos.dto.ItemPedidoRequestDTO;
import com.churrasqueiro.pedidos.dto.PedidoRequestDTO;
import com.churrasqueiro.pedidos.dto.PedidoResponseDTO;
import com.churrasqueiro.pedidos.dto.PedidosResumoDTO;
import com.churrasqueiro.pedidos.model.FormaPagamento;
import com.churrasqueiro.pedidos.model.ItemPedido;
import com.churrasqueiro.pedidos.model.Pedido;
import com.churrasqueiro.pedidos.model.StatusPagamento;
import com.churrasqueiro.pedidos.model.StatusPedido;
import com.churrasqueiro.pedidos.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository repository;

    public PedidoService(PedidoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarTodos(StatusPedido status) {
        List<Pedido> pedidos;
        if (status != null) {
            pedidos = repository.findByStatusOrderByDataCriacaoAsc(status);
        } else {
            pedidos = repository.findAllByOrderByDataCriacaoDesc();
        }
        return pedidos.stream().map(PedidoResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponseDTO buscarPorId(Long id) {
        Pedido pedido = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado com id: " + id));
        return PedidoResponseDTO.fromEntity(pedido);
    }

    @Transactional
    public PedidoResponseDTO criarPedido(PedidoRequestDTO dto) {
        if (dto.getItens() == null || dto.getItens().isEmpty()) {
            throw new IllegalArgumentException("O pedido deve conter pelo menos 1 item.");
        }

        Pedido pedido = new Pedido();
        pedido.setMesa(dto.getMesa() != null && !dto.getMesa().isBlank() ? dto.getMesa().trim() : "Mesa 01");
        pedido.setObservacoes(dto.getObservacoes() != null ? dto.getObservacoes().trim() : "");
        pedido.setStatus(StatusPedido.RECEBIDO);
        FormaPagamento forma = dto.getFormaPagamento() != null ? dto.getFormaPagamento() : FormaPagamento.ESPECIE;
        pedido.setFormaPagamento(forma);
        pedido.setStatusPagamento(
                (forma == FormaPagamento.CREDITO || forma == FormaPagamento.DEBITO)
                        ? StatusPagamento.PAGO
                        : StatusPagamento.PENDENTE
        );
        pedido.setDataCriacao(LocalDateTime.now());

        BigDecimal totalCalculado = BigDecimal.ZERO;

        for (ItemPedidoRequestDTO itemDto : dto.getItens()) {
            String nome = itemDto.getNome() != null && !itemDto.getNome().isBlank() ? itemDto.getNome().trim() : "Item";
            int qtd = itemDto.getQuantidade() != null ? itemDto.getQuantidade() : 1;
            BigDecimal preco = itemDto.getPreco() != null ? itemDto.getPreco() : BigDecimal.ZERO;

            if (qtd <= 0) {
                throw new IllegalArgumentException("A quantidade do item '" + nome + "' deve ser maior que zero.");
            }
            if (preco.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("O preço do item '" + nome + "' não pode ser negativo.");
            }

            ItemPedido item = new ItemPedido(nome, qtd, preco);
            pedido.adicionarItem(item);

            totalCalculado = totalCalculado.add(preco.multiply(BigDecimal.valueOf(qtd)));
        }

        pedido.setTotal(totalCalculado);

        Pedido salvo = repository.save(pedido);
        return PedidoResponseDTO.fromEntity(salvo);
    }

    @Transactional
    public PedidoResponseDTO atualizarPedido(Long id, PedidoRequestDTO dto) {
        Pedido pedido = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado com id: " + id));

        if (pedido.getStatus() == StatusPedido.ENTREGUE) {
            throw new IllegalStateException("Pedido já foi entregue e não pode ser alterado.");
        }

        if (dto.getMesa() != null && !dto.getMesa().isBlank()) {
            pedido.setMesa(dto.getMesa().trim());
        }
        if (dto.getObservacoes() != null) {
            pedido.setObservacoes(dto.getObservacoes().trim());
        }

        Pedido atualizado = repository.save(pedido);
        return PedidoResponseDTO.fromEntity(atualizado);
    }

    @Transactional
    public PedidoResponseDTO atualizarStatus(Long id, StatusPedido novoStatus) {
        Pedido pedido = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado com id: " + id));

        if (pedido.getStatus() == StatusPedido.ENTREGUE) {
            throw new IllegalStateException("Pedido já foi entregue e não pode voltar de status.");
        }

        pedido.setStatus(novoStatus);
        Pedido atualizado = repository.save(pedido);
        return PedidoResponseDTO.fromEntity(atualizado);
    }

    @Transactional
    public PedidoResponseDTO confirmarPagamento(Long id) {
        Pedido pedido = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado com id: " + id));

        pedido.setStatusPagamento(StatusPagamento.PAGO);
        Pedido atualizado = repository.save(pedido);
        return PedidoResponseDTO.fromEntity(atualizado);
    }

    @Transactional(readOnly = true)
    public PedidosResumoDTO obterResumo() {
        List<Pedido> pedidos = repository.findAll();
        long totalPedidos = pedidos.size();
        long entregues = pedidos.stream()
                .filter(p -> p.getStatus() == StatusPedido.ENTREGUE)
                .count();
        long emAberto = totalPedidos - entregues;

        BigDecimal faturamentoTotal = pedidos.stream()
                .map(p -> p.getTotal() != null ? p.getTotal() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal ticketMedio = totalPedidos > 0
                ? faturamentoTotal.divide(BigDecimal.valueOf(totalPedidos), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return new PedidosResumoDTO(faturamentoTotal, ticketMedio, totalPedidos, entregues, emAberto);
    }

    @Transactional
    public void deletar(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Pedido não encontrado com id: " + id);
        }
        repository.deleteById(id);
    }
}
