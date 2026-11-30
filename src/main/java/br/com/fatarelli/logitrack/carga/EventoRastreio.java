package br.com.fatarelli.logitrack.carga;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "evento_rastreio")
public class EventoRastreio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "carga_id")
    private Carga carga;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private StatusCarga status;

    @Column(name = "local_evento", length = 100)
    private String local;

    @Column(length = 255)
    private String observacao;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    protected EventoRastreio() {
    }

    EventoRastreio(Carga carga, StatusCarga status, String local, String observacao, LocalDateTime dataHora) {
        this.carga = carga;
        this.status = status;
        this.local = local;
        this.observacao = observacao;
        this.dataHora = dataHora;
    }

    public Long getId() { return id; }
    public Carga getCarga() { return carga; }
    public StatusCarga getStatus() { return status; }
    public String getLocal() { return local; }
    public String getObservacao() { return observacao; }
    public LocalDateTime getDataHora() { return dataHora; }
}
