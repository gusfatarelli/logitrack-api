package br.com.fatarelli.logitrack.kpi;

import br.com.fatarelli.logitrack.carga.Carga;
import br.com.fatarelli.logitrack.carga.CargaRepository;
import br.com.fatarelli.logitrack.carga.StatusCarga;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class KpiServiceTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-03-15T15:00:00Z"), ZoneId.of("America/Sao_Paulo"));

    @Test
    void calculaTaxaNoPrazoAtrasadasETempoMedio() {
        // duas entregues no prazo (24h e 48h de trânsito), uma atrasada (72h), uma em aberto atrasada
        Carga a = entregue("Rota Sul", LocalDate.of(2026, 3, 10), LocalDateTime.of(2026, 3, 8, 10, 0), 24);
        Carga b = entregue("Rota Sul", LocalDate.of(2026, 3, 12), LocalDateTime.of(2026, 3, 9, 10, 0), 48);
        Carga c = entregue("Expresso Ipê", LocalDate.of(2026, 3, 5), LocalDateTime.of(2026, 3, 4, 10, 0), 72);
        Carga d = new Carga("LT-4", "A", "B", BigDecimal.ONE, "Expresso Ipê", LocalDate.of(2026, 3, 14));

        CargaRepository repository = mock(CargaRepository.class);
        when(repository.findByPrevisaoEntregaBetween(any(), any())).thenReturn(List.of(a, b, c, d));

        KpiResponse kpi = new KpiService(repository, clock).calcular(null, null);

        assertThat(kpi.totalCargas()).isEqualTo(4);
        assertThat(kpi.entregues()).isEqualTo(3);
        assertThat(kpi.entreguesNoPrazo()).isEqualTo(2);
        assertThat(kpi.taxaEntregaNoPrazo()).isEqualTo(66.7);
        assertThat(kpi.atrasadasEmAberto()).isEqualTo(1);
        assertThat(kpi.tempoMedioTransitoHoras()).isEqualTo(48.0);
        assertThat(kpi.cargasPorStatus()).containsEntry(StatusCarga.AGUARDANDO_COLETA, 1L);

        // Rota Sul tem 100% no prazo, então aparece primeiro
        assertThat(kpi.porTransportadora().get(0).transportadora()).isEqualTo("Rota Sul");
        assertThat(kpi.porTransportadora().get(1).taxaNoPrazo()).isEqualTo(0.0);
    }

    @Test
    void semCargasNaoQuebra() {
        CargaRepository repository = mock(CargaRepository.class);
        when(repository.findByPrevisaoEntregaBetween(any(), any())).thenReturn(List.of());

        KpiResponse kpi = new KpiService(repository, clock).calcular(null, null);

        assertThat(kpi.taxaEntregaNoPrazo()).isZero();
        assertThat(kpi.tempoMedioTransitoHoras()).isNull();
    }

    private Carga entregue(String transportadora, LocalDate previsao, LocalDateTime coleta, int horasDeTransito) {
        Carga carga = new Carga("LT-x", "A", "B", BigDecimal.ONE, transportadora, previsao);
        carga.atualizarStatus(StatusCarga.EM_TRANSITO, null, null, coleta);
        carga.atualizarStatus(StatusCarga.SAIU_PARA_ENTREGA, null, null, coleta.plusHours(horasDeTransito - 1));
        carga.atualizarStatus(StatusCarga.ENTREGUE, null, null, coleta.plusHours(horasDeTransito));
        return carga;
    }
}
