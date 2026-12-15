package br.com.pedroaragoni.inventario.model;

import jakarta.persistence.*;

@Entity
@Table(name = "fabricante")
public class Fabricante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_fabricante")
    private Long id;

    // Escola à qual o fabricante pertence.
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_escola", nullable = false, updatable = false)
    private Escola escola;

    @Column(name = "nome", nullable = false,
    length = 100)
    private String nome;

    @Column(name = "ativo", nullable = false)
    private boolean ativo = true;

    protected Fabricante() {
    }

    public Fabricante(String nome, Escola escola) {
        this.nome = nome;
        this.escola = escola;
    }

    public String getNome() {
        return nome;
    }

    public Long getId() {
        return id;
    }

    public Escola getEscola() {
        return escola;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void alterarNome(String nome) {
        this.nome = nome;
    }

    public void inativar() {
        this.ativo = false;
    }

    public void reativar() {
        this.ativo = true;
    }
}
