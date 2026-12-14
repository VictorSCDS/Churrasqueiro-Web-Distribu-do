package com.seguranca_service.controller;

import com.seguranca_service.dto.TokenRequestDto;
import com.seguranca_service.dto.TokenResponseDto;
import com.seguranca_service.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tokens")
public class TokenController {

    private final JwtService jwtService;
    private final String internalSecret;

    public TokenController(
            JwtService jwtService,
            @Value("${security.internal-secret}") String internalSecret
    ) {
        this.jwtService = jwtService;
        this.internalSecret = internalSecret;
    }

    @PostMapping("/gerar")
    public ResponseEntity<TokenResponseDto> gerar(
            @RequestHeader(value = "X-Internal-Secret", required = false) String headerSecret,
            @RequestBody TokenRequestDto request
    ) {
        if (headerSecret == null || !headerSecret.equals(internalSecret)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String token = jwtService.gerarToken(request);
        return ResponseEntity.ok(new TokenResponseDto(
                token,
                "Bearer",
                request.nome(),
                request.cargo()
        ));
    }
}