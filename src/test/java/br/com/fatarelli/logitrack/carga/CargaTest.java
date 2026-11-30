package br.com.fatarelli.logitrack.carga;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CargaTest {

    private Carga carga;

    @BeforeEach
    void setUp() {
        carga = new Carga("LT-00001", "Campinas/SP", "Curitiba/PR", new BigDecimal("500"),
                "Rota Sul Cargas", LocalDate.of(2026, 3, 10));
    }

    @Test
    void cargaNovaComecaAguardandoColeta() {
        assertThat(carga.getStatus()).isEqualTo(StatusCarga.AGUARDANDO_COLETA);
        assertThat(carga.getEventos()).isEmpty();
    }

    @Test
    void primeiraMovimentacaoEmTransitoRegistraDataDeColeta() {
        LocalDateTime coleta = LocalDateTime.of(2026, 3, 8, 9, 0);

        carga.atualizarStatus(StatusCarga.EM_TRANSITO, "Campinas/SP", null, coleta);
        carga.atualizarStatus(StatusCarga.EM_TRANSITO, "Registro/SP", null, coleta.plusHours(6));

        assertThat(carga.getDataColeta()).isEqualTo(coleta);
        assertThat(carga.getEventos()).hasSize(2);
    }

    @Test
    void naoDeixaPularDeAguardandoDiretoPraEntregue() {
        assertThatThrownBy(() -> carga.atualizarStatus(StatusCarga.ENTREGUE, null, null, LocalDateTime.now()))
                .isInstanceOf(TransicaoInvalidaException.class);
    }

    @Test
    void cargaEntregueNaoMudaMais() {
        entregarEm(LocalDateTime.of(2026, 3, 9, 15, 0));

        assertThatThrownBy(() -> carga.atualizarStatus(StatusCarga.EM_TRANSITO, null, null, LocalDateTime.now()))
                .isInstanceOf(TransicaoInvalidaException.class);
    }

    @Test
    void entregaNoDiaDaPrevisaoContaComoNoPrazo() {
        entregarEm(LocalDateTime.of(2026, 3, 10, 23, 30));
        assertThat(carga.entregueNoPrazo()).isTrue();
    }

    @Test
    void entregaDepoisDaPrevisaoEstaAtrasada() {
        entregarEm(LocalDateTime.of(2026, 3, 11, 8, 0));
        assertThat(carga.entregueNoPrazo()).isFalse();
    }

    private void entregarEm(LocalDateTime quando) {
        carga.atualizarStatus(StatusCarga.EM_TRANSITO, null, null, quando.minusDays(2));
        carga.atualizarStatus(StatusCarga.SAIU_PARA_ENTREGA, null, null, quando.minusHours(4));
        carga.atualizarStatus(StatusCarga.ENTREGUE, null, null, quando);
    }
}
