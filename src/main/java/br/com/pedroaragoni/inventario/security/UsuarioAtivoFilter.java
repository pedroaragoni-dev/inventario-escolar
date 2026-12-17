package br.com.pedroaragoni.inventario.security;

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

            boolean acessoPermitido = usuarioRepository
                    .findByEmailIgnoreCase(autenticacao.getName())
                    .filter(usuario -> usuario.isAtivo()
                            && usuario.getEscola().isAtivo())
                    .isPresent();

            if (!acessoPermitido) {

                // Encerra a sessão do usuário inativo.
                new SecurityContextLogoutHandler()
                        .logout(request, response, autenticacao);

                // Retorna à tela de login.
                response.sendRedirect(
                        request.getContextPath() + "/login?inativo");

                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}