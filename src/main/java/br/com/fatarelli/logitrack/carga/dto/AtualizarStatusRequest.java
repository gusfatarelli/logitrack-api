package br.com.fatarelli.logitrack.carga.dto;

import br.com.fatarelli.logitrack.carga.StatusCarga;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AtualizarStatusRequest(
        @NotNull(message = "informe o novo status")
        StatusCarga status,

        @Size(max = 100)
        String local,

        @Size(max = 255)
        String observacao
) {
}
