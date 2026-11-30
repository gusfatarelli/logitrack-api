package br.com.fatarelli.logitrack.carga.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record NovaCargaRequest(
        @NotBlank(message = "informe a cidade de origem")
        @Size(max = 100)
        String origem,

        @NotBlank(message = "informe a cidade de destino")
        @Size(max = 100)
        String destino,

        @NotNull(message = "informe o peso")
        @Positive(message = "o peso precisa ser maior que zero")
        @Digits(integer = 8, fraction = 2)
        BigDecimal pesoKg,

        @NotBlank(message = "informe a transportadora")
        @Size(max = 100)
        String transportadora,

        @NotNull(message = "informe a previsão de entrega")
        LocalDate previsaoEntrega
) {
}
