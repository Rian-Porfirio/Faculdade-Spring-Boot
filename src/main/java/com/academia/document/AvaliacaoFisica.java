package com.academia.document;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


@Document(collection = "avaliacoes_fisicas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AvaliacaoFisica {

    @Id
    private String id;

    private Long alunoId;

    private Double peso;

    private Double altura;

    private Double percentualGordura;

    private String anotacoesMedicas;
}
