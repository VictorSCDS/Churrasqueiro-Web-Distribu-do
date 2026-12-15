package com.churrasqueiro.gestao.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class RecuperacaoSenhaConsumer {
    
    private static final Logger log = LoggerFactory.getLogger(RecuperacaoSenhaConsumer.class);
    @KafkaListener(topics = "recuperacao-senha", groupId = "gestao-group")
    public void consumirSolicitacao(Map<String, Object> evento) {
        log.info(">>> [KAFKA][recuperacao-senha] Notificação para {} ({}): código de redefinição = {}",
                evento.get("nome"),
                evento.get("email"),
                evento.get("codigo"));
    }
}
