package br.com.pedroaragoni.inventario.service;

import br.com.pedroaragoni.inventario.model.Escola;
import br.com.pedroaragoni.inventario.model.Usuario;
import br.com.pedroaragoni.inventario.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class EscolaService {

    private final UsuarioRepository usuarioRepository;

    public EscolaService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Escola obterEscolaAtual() {

        Authentication autenticacao = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (autenticacao == null
                || !autenticacao.isAuthenticated()) {

            throw new AccessDeniedException(
                    "É necessário estar autenticado");
        }

        Usuario usuario = usuarioRepository
                .findByEmailIgnoreCase(autenticacao.getName())
                .orElseThrow(() -> new AccessDeniedException(
                        "Usuário não encontrado"));

        if (!usuario.isAtivo()) {
            throw new AccessDeniedException(
                    "Usuário inativo");
        }

        Escola escola = usuario.getEscola();

        if (!escola.isAtivo()) {
            throw new AccessDeniedException(
                    "Escola inativa");
        }

        return escola;
    }
}