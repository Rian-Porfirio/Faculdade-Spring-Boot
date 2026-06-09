package com.academia.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AvaliacaoFisicaRequestDTO {

    @NotNull(message = "O id do aluno e obrigatorio")
    private Long alunoId;

    private Double peso;
    private Double altura;
    private Double percentualGordura;
    private String anotacoesMedicas;
}
