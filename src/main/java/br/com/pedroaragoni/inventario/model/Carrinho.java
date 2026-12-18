package br.com.pedroaragoni.inventario.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "carrinho")
public class Carrinho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_carrinho")
    private Long id;

    // Escola à qual o carrinho pertence.
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_escola", nullable = false, updatable = false)
    private Escola escola;

    // Localização atual do carrinho.
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_localizacao", nullable = false)
    private Localizacao localizacao;

    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Column(name = "capacidade_equipamentos", nullable = false)
    private int capacidadeEquipamentos;

    @Column(name = "quantidade_carregadores", nullable = false)
    private int quantidadeCarregadores;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    @Column(name = "ativo", nullable = false)
    private boolean ativo = true;

    @Column(name = "data_cadastro", nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    @Column(name = "data_atualizacao", nullable = false)
    private LocalDateTime dataAtualizacao;

    protected Carrinho() {
    }

    public Carrinho(
            String nome,
            Localizacao localizacao,
            int capacidadeEquipamentos,
            int quantidadeCarregadores,
            String observacoes,
            Escola escola) {

        this.nome = nome;
        this.localizacao = localizacao;
        this.capacidadeEquipamentos = capacidadeEquipamentos;
        this.quantidadeCarregadores = quantidadeCarregadores;
        this.observacoes = observacoes;
        this.escola = escola;
    }

    // Define as datas durante o cadastro.
    @PrePersist
    protected void aoCadastrar() {
        LocalDateTime agora = LocalDateTime.now();

        this.dataCadastro = agora;
        this.dataAtualizacao = agora;
    }

    // Atualiza a data quando houver alterações.
    @PreUpdate
    protected void aoAtualizar() {
        this.dataAtualizacao = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Escola getEscola() {
        return escola;
    }

    public Localizacao getLocalizacao() {
        return localizacao;
    }

    public String getNome() {
        return nome;
    }

    public int getCapacidadeEquipamentos() {
        return capacidadeEquipamentos;
    }

    public int getQuantidadeCarregadores() {
        return quantidadeCarregadores;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }

    // Atualiza as informações do carrinho.
    public void atualizarDados(
            String nome,
            int capacidadeEquipamentos,
            int quantidadeCarregadores,
            String observacoes) {

        this.nome = nome;
        this.capacidadeEquipamentos = capacidadeEquipamentos;
        this.quantidadeCarregadores = quantidadeCarregadores;
        this.observacoes = observacoes;
    }

    // Permite transferir o carrinho para outra sala.
    public void alterarLocalizacao(Localizacao localizacao) {
        this.localizacao = localizacao;
    }

    public void inativar() {
        this.ativo = false;
    }

    public void reativar() {
        this.ativo = true;
    }
}