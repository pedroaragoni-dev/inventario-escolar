package br.com.pedroaragoni.inventario.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "convite")
public class Convite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_convite")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_escola",
            nullable = false,
            updatable = false)
    private Escola escola;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_usuario_criador",
            nullable = false,
            updatable = false)
    private Usuario criador;

    @Column(nullable = false, length = 254,
            updatable = false)
    private String email;

    @Column(name = "token_hash",
            nullable = false,
            unique = true,
            length = 64,
            updatable = false)
    private String tokenHash;

    @Column(name = "data_criacao",
            nullable = false,
            updatable = false)
    private Instant dataCriacao;

    @Column(name = "data_expiracao",
            nullable = false,
            updatable = false)
    private Instant dataExpiracao;

    @Column(name = "data_utilizacao")
    private Instant dataUtilizacao;

    @Column(name = "data_cancelamento")
    private Instant dataCancelamento;

    protected Convite() {
    }

    public Convite(Usuario criador,
                   String email,
                   String tokenHash) {

        this.criador = criador;
        this.escola = criador.getEscola();
        this.email = email;
        this.tokenHash = tokenHash;
        this.dataCriacao = Instant.now();

        // Validade de 48 horas.
        this.dataExpiracao = dataCriacao.plus(
                48, ChronoUnit.HOURS);
    }

    public Long getId() {
        return id;
    }

    public Escola getEscola() {
        return escola;
    }

    public Usuario getCriador() {
        return criador;
    }

    public String getEmail() {
        return email;
    }

    public Instant getDataCriacao() {
        return dataCriacao;
    }

    public Instant getDataExpiracao() {
        return dataExpiracao;
    }

    public Instant getDataUtilizacao() {
        return dataUtilizacao;
    }

    public Instant getDataCancelamento() {
        return dataCancelamento;
    }

    public boolean isUtilizado() {
        return dataUtilizacao != null;
    }

    public boolean isCancelado() {
        return dataCancelamento != null;
    }

    public boolean isExpirado() {
        return !Instant.now().isBefore(dataExpiracao);
    }

    public boolean isPendente() {
        return !isUtilizado()
                && !isCancelado()
                && !isExpirado();
    }

    public void marcarComoUtilizado() {

        if (!isPendente()) {
            throw new IllegalStateException(
                    "Este convite não está mais disponível");
        }

        this.dataUtilizacao = Instant.now();
    }

    public void cancelar() {

        if (!isPendente()) {
            throw new IllegalStateException(
                    "Este convite não pode ser cancelado");
        }

        this.dataCancelamento = Instant.now();
    }
}