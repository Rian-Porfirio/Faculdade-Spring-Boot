package com.academia.controller;

import com.academia.dto.TokenResponseDTO;
import com.academia.dto.ValidacaoTokenDTO;
import com.academia.service.AcessoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/acessos")
@RequiredArgsConstructor
public class AcessoController {

    private final AcessoService acessoService;

    @PostMapping("/gerar/{alunoId}")
    public TokenResponseDTO gerar(@PathVariable Long alunoId) {
        return new TokenResponseDTO(acessoService.gerarToken(alunoId));
    }

    @GetMapping("/validar/{token}")
    public ValidacaoTokenDTO validar(@PathVariable String token) {
        return new ValidacaoTokenDTO(acessoService.validarToken(token));
    }
}
