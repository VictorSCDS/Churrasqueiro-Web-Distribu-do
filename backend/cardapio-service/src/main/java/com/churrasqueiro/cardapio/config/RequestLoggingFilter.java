package com.churrasqueiro.cardapio.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.InetAddress;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Value("${spring.application.name:cardapio-service}")
    private String appName;

    @Value("${server.port:8082}")
    private String serverPort;

    @Value("${spring.datasource.url:N/A}")
    private String datasourceUrl;

    @Value("${spring.data.redis.sentinel.nodes:N/A}")
    private String redisNodes;

    private String resolverHost() {
        try {
            InetAddress local = InetAddress.getLocalHost();
            return local.getHostName() + " (" + local.getHostAddress() + ")";
        } catch (Exception e) {
            return "desconhecido";
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/actuator");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        long inicio = System.currentTimeMillis();
        response.setHeader("X-Rastreio-No", appName + " @ " + resolverHost() + ":" + serverPort);
        response.setHeader("X-Rastreio-Banco", datasourceUrl);
        try {
            filterChain.doFilter(request, response);
        } finally {
            long duracaoMs = System.currentTimeMillis() - inicio;
            int status = response.getStatus();
            String msg = String.format(
                    "[RASTREIO] SERVICO=%s | NO=%s | PORTA=%s | %s %s | STATUS=%d | TEMPO=%dms | BANCO=%s | REDIS_SENTINEL=%s",
                    appName, resolverHost(), serverPort,
                    request.getMethod(), request.getRequestURI(),
                    status, duracaoMs, datasourceUrl, redisNodes
            );
            if (status >= 400) {
                log.warn(msg);
            } else {
                log.info(msg);
            }
        }
    }
}
