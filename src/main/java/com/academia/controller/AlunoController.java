package com.academia.controller;

import com.academia.dto.AlunoRequestDTO;
import com.academia.dto.RankingDTO;
import com.academia.entity.Aluno;
import com.academia.service.AlunoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alunos")
@RequiredArgsConstructor
public class AlunoController {

    private final AlunoService alunoService;

    @PostMapping
    public ResponseEntity<Aluno> cadastrar(@Valid @RequestBody AlunoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(alunoService.cadastrar(dto));
    }

    @GetMapping("/ativos")
    public List<Aluno> listarAtivos() {
        return alunoService.listarAtivos();
    }

    @GetMapping("/ranking")
    public List<RankingDTO> ranking() {
        return alunoService.ranking();
    }
}
