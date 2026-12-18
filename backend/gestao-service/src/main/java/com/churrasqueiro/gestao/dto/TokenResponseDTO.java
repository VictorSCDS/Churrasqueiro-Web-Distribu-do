package com.churrasqueiro.gestao.dto;

public record TokenResponseDTO(
        String token,
        String tipo,
        String nome,
        String cargo
) {
}