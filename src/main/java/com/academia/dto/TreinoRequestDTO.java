package com.academia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TreinoRequestDTO {

    @NotBlank(message = "O nome do treino e obrigatorio")
    private String nomeTreino;

    private String focoPrincipal;

    @NotNull(message = "O id do instrutor e obrigatorio")
    private Long instrutorId;
}
