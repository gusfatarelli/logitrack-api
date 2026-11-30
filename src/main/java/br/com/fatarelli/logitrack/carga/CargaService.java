package br.com.fatarelli.logitrack.carga;

import br.com.fatarelli.logitrack.carga.dto.AtualizarStatusRequest;
import br.com.fatarelli.logitrack.carga.dto.CargaResponse;
import br.com.fatarelli.logitrack.carga.dto.EventoResponse;
import br.com.fatarelli.logitrack.carga.dto.NovaCargaRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CargaService {

    private final CargaRepository repository;
    private final Clock clock;

    public CargaService(CargaRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public CargaResponse cadastrar(NovaCargaRequest dados) {
        if (dados.previsaoEntrega().isBefore(hoje())) {
            throw new RegraNegocioException("A previsão de entrega não pode ser uma data que já passou");
        }

        Carga carga = new Carga(
                gerarCodigo(),
                dados.origem().trim(),
                dados.destino().trim(),
                dados.pesoKg(),
                dados.transportadora().trim(),
                dados.previsaoEntrega()
        );
        repository.save(carga);
        return CargaResponse.de(carga, hoje());
    }

    @Transactional(readOnly = true)
    public Page<CargaResponse> listar(StatusCarga status, String transportadora, Pageable pageable) {
        String filtroTransportadora = transportadora == null ? "" : transportadora.trim();
        return repository.buscar(status, filtroTransportadora, pageable)
                .map(c -> CargaResponse.de(c, hoje()));
    }

    @Transactional(readOnly = true)
    public CargaResponse buscarPorCodigo(String codigo) {
        return CargaResponse.de(encontrar(codigo), hoje());
    }

    @Transactional
    public EventoResponse atualizarStatus(String codigo, AtualizarStatusRequest dados) {
        Carga carga = encontrar(codigo);
        EventoRastreio evento = carga.atualizarStatus(dados.status(), dados.local(), dados.observacao(),
                LocalDateTime.now(clock));
        return EventoResponse.de(evento);
    }

    @Transactional(readOnly = true)
    public List<EventoResponse> historico(String codigo) {
        return encontrar(codigo).getEventos().stream()
                .map(EventoResponse::de)
                .toList();
    }

    private Carga encontrar(String codigo) {
        return repository.findByCodigo(codigo.toUpperCase())
                .orElseThrow(() -> new CargaNaoEncontradaException(codigo));
    }

    // Código no formato LT-00001. Simples e legível pro cliente final.
    // Obs: com muitos cadastros ao mesmo tempo poderia repetir; aí o UNIQUE do banco barra.
    private String gerarCodigo() {
        long proximo = repository.maiorId() + 1;
        return String.format("LT-%05d", proximo);
    }

    private LocalDate hoje() {
        return LocalDate.now(clock);
    }
}
