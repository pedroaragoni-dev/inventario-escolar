package br.com.pedroaragoni.inventario.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "movimentacao_equipamento")
public class MovimentacaoEquipamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimentacao")
    private Long id;

    // Escola à qual a movimentação pertence.
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_escola", nullable = false, updatable = false)
    private Escola escola;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_equipamento", nullable = false)
    private Equipamento equipamento;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_localizacao_origem", nullable = false)
    private Localizacao origem;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_localizacao_destino", nullable = false)
    private Localizacao destino;

    @Column(name = "data_movimentacao",
            nullable = false,
            updatable = false)
    private LocalDateTime dataMovimentacao;

    protected MovimentacaoEquipamento() {
    }

    public MovimentacaoEquipamento(
            Equipamento equipamento,
            Localizacao origem,
            Localizacao destino) {

        this.equipamento = equipamento;
        this.origem = origem;
        this.destino = destino;
        this.dataMovimentacao = LocalDateTime.now();
        this.escola = equipamento.getEscola();
    }

    public Long getId() {
        return id;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public Localizacao getOrigem() {
        return origem;
    }

    public Localizacao getDestino() {
        return destino;
    }

    public LocalDateTime getDataMovimentacao() {
        return dataMovimentacao;
    }

    public Escola getEscola() {
        return escola;
    }
}