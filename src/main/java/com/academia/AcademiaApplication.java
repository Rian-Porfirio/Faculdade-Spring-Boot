package com.academia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal da aplicacao.
 * @SpringBootApplication agrega tres anotacoes:
 *   - @Configuration: marca a classe como fonte de beans
 *   - @EnableAutoConfiguration: ativa a auto-configuracao do Spring Boot
 *   - @ComponentScan: varre o pacote com.academia procurando componentes
 */
@SpringBootApplication
public class AcademiaApplication {

    public static void main(String[] args) {
        SpringApplication.run(AcademiaApplication.class, args);
    }
}
