package br.com.fatarelli.logitrack.config;

import br.com.fatarelli.logitrack.carga.Carga;
import br.com.fatarelli.logitrack.carga.CargaRepository;
import br.com.fatarelli.logitrack.carga.StatusCarga;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Popula o banco com algumas cargas pra o painel não abrir vazio.
 * As datas são relativas a hoje, então os gráficos sempre têm dado no período padrão.
 * Desliga com DADOS_EXEMPLO=false.
 */
@Component
@ConditionalOnProperty(name = "app.dados-exemplo", havingValue = "true")
public class DadosDeExemplo implements CommandLineRunner {

    private final CargaRepository repository;
    private final Clock clock;
    private int sequencia = 0;

    public DadosDeExemplo(CargaRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        LocalDateTime agora = LocalDateTime.now(clock);
        LocalDate hoje = agora.toLocalDate();

        // entregues no prazo
        entregue("Campinas/SP", "Curitiba/PR", "820.50", "Rota Sul Cargas", hoje.minusDays(20), agora.minusDays(24), agora.minusDays(21));
        entregue("São Paulo/SP", "Belo Horizonte/MG", "1340.00", "Expresso Ipê", hoje.minusDays(15), agora.minusDays(18), agora.minusDays(16));
        entregue("Jundiaí/SP", "Rio de Janeiro/RJ", "455.80", "Transportes Vale Verde", hoje.minusDays(10), agora.minusDays(12), agora.minusDays(10));
        entregue("Sorocaba/SP", "Londrina/PR", "2100.00", "Rota Sul Cargas", hoje.minusDays(6), agora.minusDays(9), agora.minusDays(7));
        entregue("Guarulhos/SP", "Uberlândia/MG", "760.30", "Expresso Ipê", hoje.minusDays(3), agora.minusDays(6), agora.minusDays(4));

        // entregues com atraso
        entregue("São Paulo/SP", "Porto Alegre/RS", "3050.00", "Transportes Vale Verde", hoje.minusDays(12), agora.minusDays(16), agora.minusDays(9));
        entregue("Ribeirão Preto/SP", "Goiânia/GO", "980.00", "Expresso Ipê", hoje.minusDays(8), agora.minusDays(11), agora.minusDays(5));

        // em andamento
        Carga c1 = nova("Campinas/SP", "Florianópolis/SC", "1500.00", "Rota Sul Cargas", hoje.plusDays(2));
        c1.atualizarStatus(StatusCarga.EM_TRANSITO, "Campinas/SP", "Coletada no CD", agora.minusDays(1));

        Carga c2 = nova("Santos/SP", "Salvador/BA", "4200.00", "Transportes Vale Verde", hoje.minusDays(1));
        c2.atualizarStatus(StatusCarga.EM_TRANSITO, "Santos/SP", "Saiu do porto", agora.minusDays(5));
        c2.atualizarStatus(StatusCarga.EM_TRANSITO, "Vitória da Conquista/BA", "Parada para descanso do motorista", agora.minusDays(2));

        Carga c3 = nova("São José dos Campos/SP", "Belo Horizonte/MG", "610.00", "Expresso Ipê", hoje);
        c3.atualizarStatus(StatusCarga.EM_TRANSITO, "São José dos Campos/SP", null, agora.minusDays(2));
        c3.atualizarStatus(StatusCarga.SAIU_PARA_ENTREGA, "Belo Horizonte/MG", "Rota da manhã", agora.minusHours(3));

        nova("Osasco/SP", "Campo Grande/MS", "890.00", "Rota Sul Cargas", hoje.plusDays(5));
        nova("Barueri/SP", "Recife/PE", "2750.00", "Expresso Ipê", hoje.plusDays(9));

        Carga cancelada = nova("Limeira/SP", "Cuiabá/MT", "1200.00", "Transportes Vale Verde", hoje.plusDays(4));
        cancelada.atualizarStatus(StatusCarga.CANCELADA, null, "Cliente cancelou o pedido", agora.minusDays(1));
    }

    private Carga nova(String origem, String destino, String peso, String transportadora, LocalDate previsao) {
        sequencia++;
        Carga carga = new Carga(String.format("LT-%05d", sequencia), origem, destino,
                new BigDecimal(peso), transportadora, previsao);
        return repository.save(carga);
    }

    private void entregue(String origem, String destino, String peso, String transportadora,
                          LocalDate previsao, LocalDateTime coleta, LocalDateTime entrega) {
        Carga carga = nova(origem, destino, peso, transportadora, previsao);
        carga.atualizarStatus(StatusCarga.EM_TRANSITO, origem, "Coletada", coleta);
        carga.atualizarStatus(StatusCarga.SAIU_PARA_ENTREGA, destino, null, entrega.minusHours(5));
        carga.atualizarStatus(StatusCarga.ENTREGUE, destino, "Recebido na portaria", entrega);
    }
}
