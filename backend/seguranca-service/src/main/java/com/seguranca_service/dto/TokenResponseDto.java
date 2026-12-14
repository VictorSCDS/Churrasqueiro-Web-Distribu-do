package com.seguranca_service.dto;

public record TokenResponseDto(
        String token,
        String tipo,
        String nome,
        String cargo
) {
}
