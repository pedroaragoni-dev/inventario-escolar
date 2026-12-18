package br.com.pedroaragoni.inventario.security;

import br.com.pedroaragoni.inventario.model.Usuario;
import br.com.pedroaragoni.inventario.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class UsuarioAtivoFilter extends OncePerRequestFilter {

    private final UsuarioRepository usuarioRepository;

    public UsuarioAtivoFilter(
            UsuarioRepository usuarioRepository) {

        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        Authentication autenticacao = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (autenticacao != null
                && autenticacao.isAuthenticated()
                && !(autenticacao instanceof AnonymousAuthenticationToken)) {

            if (!(autenticacao.getPrincipal()
                    instanceof UsuarioAutenticado dadosSessao)) {

                encerrarSessao(request, response,
                        autenticacao, "sessaoExpirada");
                return;
            }

            Usuario usuario = usuarioRepository
                    .findById(dadosSessao.getUsuarioId())
                    .orElse(null);

            // Verifica se o usuário ou a escola foram inativados.
            if (usuario == null
                    || !usuario.isAtivo()
                    || !usuario.getEscola().isAtivo()) {

                encerrarSessao(request, response,
                        autenticacao, "inativo");
                return;
            }

            // Verifica se a sessão ainda é válida.
            if (usuario.getVersaoSessao()
                    != dadosSessao.getVersaoSessao()
                    || !usuario.getEmail().equalsIgnoreCase(
                    dadosSessao.getUsername())) {

                encerrarSessao(request, response,
                        autenticacao, "sessaoExpirada");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    // Encerra a sessão e retorna ao login.
    private void encerrarSessao(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication autenticacao,
            String motivo) throws IOException {

        new SecurityContextLogoutHandler()
                .logout(request, response, autenticacao);

        response.sendRedirect(
                request.getContextPath() + "/login?" + motivo);
    }
}