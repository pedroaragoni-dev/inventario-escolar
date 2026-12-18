package br.com.pedroaragoni.inventario.security;

import br.com.pedroaragoni.inventario.model.Usuario;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;

public class UsuarioAutenticado extends User {

    private final Long usuarioId;
    private final long versaoSessao;

    public UsuarioAutenticado(Usuario usuario) {

        super(
                usuario.getEmail(),
                usuario.getSenhaHash(),
                usuario.isAtivo() && usuario.getEscola().isAtivo(),
                true,
                true,
                true,
                List.of(new SimpleGrantedAuthority(
                        "ROLE_" + usuario.getPerfil().name()))
        );

        this.usuarioId = usuario.getId();
        this.versaoSessao = usuario.getVersaoSessao();
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public long getVersaoSessao() {
        return versaoSessao;
    }
}