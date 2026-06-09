package com.academia.config;

import com.academia.entity.Instrutor;
import com.academia.entity.Plano;
import com.academia.repository.InstrutorRepository;
import com.academia.repository.PlanoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final PlanoRepository planoRepository;
    private final InstrutorRepository instrutorRepository;

    @Override
    public void run(String... args) {
        // Evita duplicar dados caso o banco ja esteja populado.
        if (planoRepository.count() == 0) {
            planoRepository.saveAll(List.of(
                    Plano.builder().nomePlano("Basico").valor(new BigDecimal("79.90")).build(),
                    Plano.builder().nomePlano("Premium").valor(new BigDecimal("149.90")).build()
            ));
        }

        if (instrutorRepository.count() == 0) {
            instrutorRepository.saveAll(List.of(
                    Instrutor.builder().nome("Joao Silva").cref("CREF-001-SP").build(),
                    Instrutor.builder().nome("Maria Souza").cref("CREF-002-SP").build()
            ));
        }
    }
}
