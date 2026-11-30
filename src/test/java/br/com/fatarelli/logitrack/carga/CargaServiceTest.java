package br.com.fatarelli.logitrack.carga;

import br.com.fatarelli.logitrack.carga.dto.CargaResponse;
import br.com.fatarelli.logitrack.carga.dto.NovaCargaRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.*;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CargaServiceTest {

    @Mock
    private CargaRepository repository;

    private CargaService service;

    // "hoje" fixo em 01/03/2026 pra o teste não depender do dia em que roda
    private final Clock clock = Clock.fixed(Instant.parse("2026-03-01T12:00:00Z"), ZoneId.of("America/Sao_Paulo"));

    @BeforeEach
    void setUp() {
        service = new CargaService(repository, clock);
    }

    @Test
    void cadastraCargaGerandoCodigoSequencial() {
        when(repository.maiorId()).thenReturn(41L);
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CargaResponse resposta = service.cadastrar(new NovaCargaRequest(
                " Campinas/SP ", "Curitiba/PR", new BigDecimal("300.00"), "Rota Sul", LocalDate.of(2026, 3, 5)));

        assertThat(resposta.codigo()).isEqualTo("LT-00042");
        assertThat(resposta.origem()).isEqualTo("Campinas/SP");
        assertThat(resposta.status()).isEqualTo(StatusCarga.AGUARDANDO_COLETA);
    }

    @Test
    void naoAceitaPrevisaoNoPassado() {
        NovaCargaRequest dados = new NovaCargaRequest("A", "B", BigDecimal.TEN, "X", LocalDate.of(2026, 2, 27));

        assertThatThrownBy(() -> service.cadastrar(dados)).isInstanceOf(RegraNegocioException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void codigoInexistenteDa404() {
        when(repository.findByCodigo("LT-99999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorCodigo("lt-99999"))
                .isInstanceOf(CargaNaoEncontradaException.class);
    }
}
