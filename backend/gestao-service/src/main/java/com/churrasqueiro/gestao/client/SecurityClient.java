package com.churrasqueiro.gestao.client;

import com.churrasqueiro.gestao.dto.TokenRequestDTO;
import com.churrasqueiro.gestao.dto.TokenResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class SecurityClient {

    private final RestClient restClient;
    private final String internalSecret;

    public SecurityClient(
            @Value("${seguranca.service.url}") String segurancaUrl,
            @Value("${security.internal-secret}") String internalSecret
    ) {
        this.restClient = RestClient.builder()
                .baseUrl(segurancaUrl)
                .build();
        this.internalSecret = internalSecret;
    }

    public TokenResponseDTO gerarToken(TokenRequestDTO request) {
        return restClient.post()
                .uri("/api/tokens/gerar")
                .header("X-Internal-Secret", internalSecret)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(TokenResponseDTO.class);
    }
}