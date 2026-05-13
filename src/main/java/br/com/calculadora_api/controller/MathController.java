package br.com.calculadora_api.controller;

import br.com.calculadora_api.controller.request.MathRequest;
import br.com.calculadora_api.service.MathService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/math")
@RequiredArgsConstructor
@Tag(name = "Math API", description = "API for mathematical operations")
public class MathController {

    private final MathService mathService;

    @PostMapping("/sum")
    @Operation(summary = "Sum two numbers")
    public Double sumPost(@RequestBody MathRequest request) {

        return mathService.sum(
                request.number1(),
                request.number2()
        );
    }

    @PostMapping("/subtract")
    @Operation(summary = "Subtract two numbers")
    public Double subtractPost(@RequestBody MathRequest request) {

        return mathService.subtract(
                request.number1(),
                request.number2()
        );
    }

    @PostMapping("/multiply")
    @Operation(summary = "Multiply two numbers")
    public Double multiplyPost(@RequestBody MathRequest request) {

        return mathService.multiply(
                request.number1(),
                request.number2()
        );
    }

    @PostMapping("/divide")
    @Operation(summary = "Divide two numbers")
    public Double dividePost(@RequestBody MathRequest request) {

        return mathService.divide(
                request.number1(),
                request.number2()
        );
    }

    @PostMapping("/power")
    @Operation(summary = "Power operation")
    public Double powerPost(@RequestBody MathRequest request) {

        return mathService.power(
                request.number1(),
                request.number2()
        );
    }
}
