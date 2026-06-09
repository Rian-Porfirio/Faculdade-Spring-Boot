package com.academia.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AcessoService {

    private final StringRedisTemplate redisTemplate;

    private static final String PREFIXO = "acesso:token:";
    private static final Duration EXPIRACAO = Duration.ofMinutes(5);

    public String gerarToken(Long alunoId) {
        String token = UUID.randomUUID().toString();
        redisTemplate.opsForValue().set(PREFIXO + token, String.valueOf(alunoId), EXPIRACAO);
        return token;
    }

    public boolean validarToken(String token) {
        Boolean existe = redisTemplate.hasKey(PREFIXO + token);
        return Boolean.TRUE.equals(existe);
    }
}
