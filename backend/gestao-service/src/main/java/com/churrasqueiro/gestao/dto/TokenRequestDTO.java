package com.churrasqueiro.gestao.dto;

public record TokenRequestDTO(
        Long id,
        String nome,
        String email,
        String cargo
) {
}