package br.com.pedroaragoni.inventario.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_escola",
            nullable = false,
            updatable = false)
    private Escola escola;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(name = "senha_hash",
            nullable = false, length = 255)
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PerfilUsuario perfil;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "versao_sessao", nullable = false)
    private long versaoSessao = 0;

    @Column(name = "data_cadastro",
            nullable = false,
            updatable = false)
    private LocalDateTime dataCadastro;

    protected Usuario() {
    }

    public Usuario(Escola escola, String nome,
                   String email, String senhaHash,
                   PerfilUsuario perfil) {

        this.escola = escola;
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
        this.perfil = perfil;
    }

    @PrePersist
    private void antesDeCadastrar() {
        this.dataCadastro = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Escola getEscola() {
        return escola;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void alterarNome(String nome) {
        this.nome = nome.trim();
    }

    public void alterarSenha(String senhaHash) {
        this.senhaHash = senhaHash;
        this.versaoSessao++;
    }

    public long getVersaoSessao() {
        return versaoSessao;
    }

    public void inativar() {
        this.ativo = false;
        this.versaoSessao++;
    }

    public void reativar() {
        this.ativo = true;
    }
}