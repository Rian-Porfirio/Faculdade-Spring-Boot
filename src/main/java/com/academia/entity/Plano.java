package com.academia.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "plano")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Plano {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nomePlano;

    @Column(nullable = false)
    private BigDecimal valor;

    @OneToMany(mappedBy = "plano")
    @JsonIgnore
    @Builder.Default
    private List<Aluno> alunos = new ArrayList<>();
}
