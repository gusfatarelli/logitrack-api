package br.com.fatarelli.logitrack.kpi;

import br.com.fatarelli.logitrack.carga.Carga;
import br.com.fatarelli.logitrack.carga.CargaRepository;
import br.com.fatarelli.logitrack.carga.RegraNegocioException;
import br.com.fatarelli.logitrack.carga.StatusCarga;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Calcula os indicadores olhando as cargas com previsão de entrega dentro do período.
 * Pra volume pequeno/médio fazer em memória com stream é tranquilo e fica fácil de ler.
 * Se a base crescer muito, o certo é levar essas contas pra uma query com GROUP BY.
 */
@Service
public class KpiService {

    private final CargaRepository repository;
    private final Clock clock;

    public KpiService(CargaRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public KpiResponse calcular(LocalDate inicio, LocalDate fim) {
        LocalDate hoje = LocalDate.now(clock);
        if (inicio == null) inicio = hoje.minusDays(30);
        if (fim == null) fim = hoje.plusDays(30);
        if (inicio.isAfter(fim)) {
            throw new RegraNegocioException("A data inicial é depois da data final");
        }

        List<Carga> cargas = repository.findByPrevisaoEntregaBetween(inicio, fim);

        Map<StatusCarga, Long> porStatus = new EnumMap<>(StatusCarga.class);
        for (StatusCarga s : StatusCarga.values()) {
            porStatus.put(s, 0L);
        }
        cargas.forEach(c -> porStatus.merge(c.getStatus(), 1L, Long::sum));

        List<Carga> entregues = cargas.stream()
                .filter(c -> c.getStatus() == StatusCarga.ENTREGUE)
                .toList();

        long noPrazo = entregues.stream().filter(Carga::entregueNoPrazo).count();

        long atrasadasEmAberto = cargas.stream()
                .filter(c -> c.getStatus() != StatusCarga.ENTREGUE && c.getStatus() != StatusCarga.CANCELADA)
                .filter(c -> hoje.isAfter(c.getPrevisaoEntrega()))
                .count();

        List<DesempenhoTransportadora> ranking = cargas.stream()
                .collect(Collectors.groupingBy(Carga::getTransportadora, TreeMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(e -> desempenho(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(DesempenhoTransportadora::taxaNoPrazo).reversed())
                .toList();

        return new KpiResponse(
                inicio,
                fim,
                cargas.size(),
                porStatus,
                entregues.size(),
                noPrazo,
                percentual(noPrazo, entregues.size()),
                atrasadasEmAberto,
                tempoMedioTransitoHoras(entregues),
                ranking
        );
    }

    private DesempenhoTransportadora desempenho(String nome, List<Carga> cargas) {
        List<Carga> entregues = cargas.stream().filter(c -> c.getStatus() == StatusCarga.ENTREGUE).toList();
        long noPrazo = entregues.stream().filter(Carga::entregueNoPrazo).count();
        return new DesempenhoTransportadora(nome, cargas.size(), entregues.size(), percentual(noPrazo, entregues.size()));
    }

    private Double tempoMedioTransitoHoras(List<Carga> entregues) {
        OptionalDouble media = entregues.stream()
                .filter(c -> c.getDataColeta() != null)
                .mapToLong(c -> Duration.between(c.getDataColeta(), c.getDataEntrega()).toMinutes())
                .average();
        if (media.isEmpty()) {
            return null;
        }
        return BigDecimal.valueOf(media.getAsDouble() / 60).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    private double percentual(long parte, long total) {
        if (total == 0) return 0.0;
        return BigDecimal.valueOf(parte * 100.0 / total).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}
