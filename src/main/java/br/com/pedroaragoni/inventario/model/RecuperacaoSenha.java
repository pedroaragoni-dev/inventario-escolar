package br.com.pedroaragoni.inventario.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "recuperacao_senha")
public class RecuperacaoSenha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_recuperacao")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_usuario",
            nullable = false,
            updatable = false)
    private Usuario usuario;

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

    protected RecuperacaoSenha() {
    }

    public RecuperacaoSenha(Usuario usuario,
                            String tokenHash) {

        this.usuario = usuario;
        this.tokenHash = tokenHash;
        this.dataCriacao = Instant.now();

        // Validade de 30 minutos.
        this.dataExpiracao = dataCriacao.plus(
                30, ChronoUnit.MINUTES);
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Instant getDataCriacao() {
        return dataCriacao;
    }

    public Instant getDataExpiracao() {
        return dataExpiracao;
    }

    public boolean isUtilizada() {
        return dataUtilizacao != null;
    }

    public boolean isCancelada() {
        return dataCancelamento != null;
    }

    public boolean isExpirada() {
        return !Instant.now().isBefore(dataExpiracao);
    }

    public boolean isPendente() {
        return !isUtilizada()
                && !isCancelada()
                && !isExpirada();
    }

    public void marcarComoUtilizada() {

        if (!isPendente()) {
            throw new IllegalStateException(
                    "Este link não está mais disponível");
        }

        this.dataUtilizacao = Instant.now();
    }

    public void cancelar() {

        if (isPendente()) {
            this.dataCancelamento = Instant.now();
        }
    }
}