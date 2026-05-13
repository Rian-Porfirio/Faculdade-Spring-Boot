package br.com.calculadora_api.controller.request;

import jakarta.validation.constraints.NotNull;

public record MathRequest(
        @NotNull(message = "Number1 is required")
        Double number1,
        @NotNull(message = "Number2 is required")
        Double number2
) {}