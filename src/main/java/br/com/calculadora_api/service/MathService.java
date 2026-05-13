package br.com.calculadora_api.service;

import org.springframework.stereotype.Service;

@Service
public class MathService {
    public Double sum(Double number1, Double number2) {
        return number1 + number2;
    }

    public Double subtract(Double number1, Double number2) {
        return number1 - number2;
    }

    public Double multiply(Double number1, Double number2) {
        return number1 * number2;
    }

    public Double divide(Double number1, Double number2) {

        if (number2 == 0) {
            throw new IllegalArgumentException("Division by zero is not allowed.");
        }

        return number1 / number2;
    }

    public Double power(Double number1, Double number2) {
        return Math.pow(number1, number2);
    }
}
