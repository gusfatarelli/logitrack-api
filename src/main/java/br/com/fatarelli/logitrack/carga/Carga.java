package br.com.fatarelli.logitrack.carga;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "carga")
public class Carga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String origem;

    @Column(nullable = false, length = 100)
    private String destino;

    @Column(name = "peso_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal pesoKg;

    @Column(nullable = false, length = 100)
    private String transportadora;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private StatusCarga status;

    @Column(name = "previsao_entrega", nullable = false)
    private LocalDate previsaoEntrega;

    @Column(name = "data_coleta")
    private LocalDateTime dataColeta;

    @Column(name = "data_entrega")
    private LocalDateTime dataEntrega;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @OneToMany(mappedBy = "carga", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dataHora ASC")
    private List<EventoRastreio> eventos = new ArrayList<>();

    protected Carga() {
        // exigido pelo JPA
    }

    public Carga(String codigo, String origem, String destino, BigDecimal pesoKg,
                 String transportadora, LocalDate previsaoEntrega) {
        this.codigo = codigo;
        this.origem = origem;
        this.destino = destino;
        this.pesoKg = pesoKg;
        this.transportadora = transportadora;
        this.previsaoEntrega = previsaoEntrega;
        this.status = StatusCarga.AGUARDANDO_COLETA;
        this.criadoEm = LocalDateTime.now();
    }

    /**
     * Muda o status e já registra o evento no histórico.
     * A regra de transição fica aqui pra ninguém conseguir pular etapa.
     */
    public EventoRastreio atualizarStatus(StatusCarga novoStatus, String local, String observacao,
                                          LocalDateTime quando) {
        if (!status.podeMudarPara(novoStatus)) {
            throw new TransicaoInvalidaException(status, novoStatus);
        }

        if (novoStatus == StatusCarga.EM_TRANSITO && dataColeta == null) {
            dataColeta = quando;
        }
        if (novoStatus == StatusCarga.ENTREGUE) {
            dataEntrega = quando;
        }

        this.status = novoStatus;
        EventoRastreio evento = new EventoRastreio(this, novoStatus, local, observacao, quando);
        eventos.add(evento);
        return evento;
    }

    public boolean entregueNoPrazo() {
        return dataEntrega != null && !dataEntrega.toLocalDate().isAfter(previsaoEntrega);
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getOrigem() { return origem; }
    public String getDestino() { return destino; }
    public BigDecimal getPesoKg() { return pesoKg; }
    public String getTransportadora() { return transportadora; }
    public StatusCarga getStatus() { return status; }
    public LocalDate getPrevisaoEntrega() { return previsaoEntrega; }
    public LocalDateTime getDataColeta() { return dataColeta; }
    public LocalDateTime getDataEntrega() { return dataEntrega; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public List<EventoRastreio> getEventos() { return eventos; }
}
