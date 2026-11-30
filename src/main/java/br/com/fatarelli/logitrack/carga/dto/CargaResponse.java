package br.com.fatarelli.logitrack.carga.dto;

import br.com.fatarelli.logitrack.carga.Carga;
import br.com.fatarelli.logitrack.carga.StatusCarga;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CargaResponse(
        String codigo,
        String origem,
        String destino,
        BigDecimal pesoKg,
        String transportadora,
        StatusCarga status,
        LocalDate previsaoEntrega,
        LocalDateTime dataColeta,
        LocalDateTime dataEntrega,
        boolean atrasada
) {
    public static CargaResponse de(Carga carga, LocalDate hoje) {
        return new CargaResponse(
                carga.getCodigo(),
                carga.getOrigem(),
                carga.getDestino(),
                carga.getPesoKg(),
                carga.getTransportadora(),
                carga.getStatus(),
                carga.getPrevisaoEntrega(),
                carga.getDataColeta(),
                carga.getDataEntrega(),
                estaAtrasada(carga, hoje)
        );
    }

    private static boolean estaAtrasada(Carga carga, LocalDate hoje) {
        return switch (carga.getStatus()) {
            case CANCELADA -> false;
            case ENTREGUE -> !carga.entregueNoPrazo();
            default -> hoje.isAfter(carga.getPrevisaoEntrega());
        };
    }
}
