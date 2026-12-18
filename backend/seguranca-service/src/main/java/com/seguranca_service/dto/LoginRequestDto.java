package com.seguranca_service.dto;

public record LoginRequestDto(
        String email,
        String senha
) {
}
