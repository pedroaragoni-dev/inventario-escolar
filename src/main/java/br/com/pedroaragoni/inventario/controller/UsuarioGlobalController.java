package br.com.pedroaragoni.inventario.controller;

import br.com.pedroaragoni.inventario.model.PerfilUsuario;
import br.com.pedroaragoni.inventario.repository.UsuarioRepository;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

@ControllerAdvice
public class UsuarioGlobalController {

    private final UsuarioRepository usuarioRepository;

    public UsuarioGlobalController(
            UsuarioRepository usuarioRepository) {

        this.usuarioRepository = usuarioRepository;
    }

    @ModelAttribute("usuarioLogado")
    public DadosUsuario obterUsuarioLogado(Principal principal) {

        if (principal == null) {
            return null;
        }

        return usuarioRepository
                .findByEmailIgnoreCase(principal.getName())
                .filter(usuario -> usuario.isAtivo()
                        && usuario.getEscola().isAtivo())
                .map(usuario -> new DadosUsuario(
                        usuario.getNome(),
                        usuario.getPerfil() == PerfilUsuario.ADMINISTRADOR
                                ? "Administrador"
                                : "Funcionário",
                        usuario.getEscola().getNome()
                ))
                .orElse(null);
    }

    public record DadosUsuario(
            String nome,
            String perfil,
            String escola
    ) {
    }
}