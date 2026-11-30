package br.com.fatarelli.logitrack.kpi;

import br.com.fatarelli.logitrack.carga.StatusCarga;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record KpiResponse(
        LocalDate inicio,
        LocalDate fim,
        long totalCargas,
        Map<StatusCarga, Long> cargasPorStatus,
        long entregues,
        long entreguesNoPrazo,
        double taxaEntregaNoPrazo,
        long atrasadasEmAberto,
        Double tempoMedioTransitoHoras,
        List<DesempenhoTransportadora> porTransportadora
) {
}
