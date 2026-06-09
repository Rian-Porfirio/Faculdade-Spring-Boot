package com.academia.service;

import com.academia.dto.TreinoRequestDTO;
import com.academia.entity.Instrutor;
import com.academia.entity.Treino;
import com.academia.repository.InstrutorRepository;
import com.academia.repository.TreinoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class TreinoService {

    private final TreinoRepository treinoRepository;
    private final InstrutorRepository instrutorRepository;

    public Treino cadastrar(TreinoRequestDTO dto) {
        Instrutor instrutor = instrutorRepository.findById(dto.getInstrutorId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Instrutor nao encontrado"));

        Treino treino = Treino.builder()
                .nomeTreino(dto.getNomeTreino())
                .focoPrincipal(dto.getFocoPrincipal())
                .instrutor(instrutor)
                .build();

        return treinoRepository.save(treino);
    }
}
