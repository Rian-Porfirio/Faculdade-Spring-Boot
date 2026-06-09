package com.academia.controller;

import com.academia.dto.TreinoRequestDTO;
import com.academia.entity.Treino;
import com.academia.service.TreinoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/treinos")
@RequiredArgsConstructor
public class TreinoController {

    private final TreinoService treinoService;

    @PostMapping
    public ResponseEntity<Treino> cadastrar(@Valid @RequestBody TreinoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(treinoService.cadastrar(dto));
    }
}
