package com.seguranca_service.dto;

public record TokenRequestDto(
        Long id,
        String nome,
        String email,
        String cargo
) {
}