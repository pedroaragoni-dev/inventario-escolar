package br.com.pedroaragoni.inventario.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "escola")
public class Escola {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_escola")
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "data_cadastro",
            nullable = false,
            updatable = false)
    private LocalDate dataCadastro;

    protected Escola() {
    }

    public Escola(String nome, String codigo) {
        this.nome = nome;
        this.codigo = codigo;
    }

    @PrePersist
    private void antesDeCadastrar() {
        this.dataCadastro = LocalDate.now();
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCodigo() {
        return codigo;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }
}