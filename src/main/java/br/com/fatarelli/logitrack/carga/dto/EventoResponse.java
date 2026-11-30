package br.com.fatarelli.logitrack.carga.dto;

import br.com.fatarelli.logitrack.carga.EventoRastreio;
import br.com.fatarelli.logitrack.carga.StatusCarga;

import java.time.LocalDateTime;

public record EventoResponse(
        StatusCarga status,
        String local,
        String observacao,
        LocalDateTime dataHora
) {
    public static EventoResponse de(EventoRastreio evento) {
        return new EventoResponse(evento.getStatus(), evento.getLocal(),
                evento.getObservacao(), evento.getDataHora());
    }
}
