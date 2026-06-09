package com.academia.controller;

import com.academia.document.AvaliacaoFisica;
import com.academia.dto.AvaliacaoFisicaRequestDTO;
import com.academia.service.AvaliacaoFisicaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/avaliacoes")
@RequiredArgsConstructor
public class AvaliacaoFisicaController {

    private final AvaliacaoFisicaService avaliacaoFisicaService;

    @PostMapping
    public ResponseEntity<AvaliacaoFisica> cadastrar(@Valid @RequestBody AvaliacaoFisicaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(avaliacaoFisicaService.cadastrar(dto));
    }

    @GetMapping("/aluno/{alunoId}")
    public List<AvaliacaoFisica> buscarPorAluno(@PathVariable Long alunoId) {
        return avaliacaoFisicaService.buscarPorAluno(alunoId);
    }
}
