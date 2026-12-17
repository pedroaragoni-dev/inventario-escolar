package br.com.pedroaragoni.inventario.service;

import br.com.pedroaragoni.inventario.model.Usuario;
import br.com.pedroaragoni.inventario.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
public class PerfilService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public PerfilService(UsuarioRepository usuarioRepository,
                         PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Identifica o usuário conectado.
    public Usuario obterUsuarioAtual() {

        var autenticacao = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (autenticacao == null
                || !autenticacao.isAuthenticated()) {

            throw new AccessDeniedException(
                    "É necessário estar autenticado");
        }

        return usuarioRepository
                .findByEmailIgnoreCase(autenticacao.getName())
                .filter(usuario -> usuario.isAtivo()
                        && usuario.getEscola().isAtivo())
                .orElseThrow(() -> new AccessDeniedException(
                        "Acesso não autorizado"));
    }

    // Permite alterar somente o próprio nome.
    @Transactional
    public void alterarNome(String nome) {

        Usuario usuario = obterUsuarioAtual();

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome é obrigatório");
        }

        nome = nome.trim();

        if (nome.length() < 2 || nome.length() > 150) {
            throw new IllegalArgumentException(
                    "O nome deve possuir entre 2 e 150 caracteres");
        }

        usuario.alterarNome(nome);

        usuarioRepository.save(usuario);
    }

    // Permite alterar a senha do usuário conectado.
    @Transactional
    public void alterarSenha(String senhaAtual,
                             String novaSenha,
                             String confirmarSenha) {

        Usuario usuario = obterUsuarioAtual();

        if (senhaAtual == null || senhaAtual.isBlank()) {
            throw new IllegalArgumentException(
                    "Informe sua senha atual");
        }

        if (senhaAtual.getBytes(StandardCharsets.UTF_8).length > 72
                || !passwordEncoder.matches(
                senhaAtual, usuario.getSenhaHash())) {

            throw new IllegalArgumentException(
                    "A senha atual está incorreta");
        }

        if (novaSenha == null || novaSenha.isBlank()
                || novaSenha.length() < 12) {

            throw new IllegalArgumentException(
                    "A nova senha deve possuir pelo menos 12 caracteres");
        }

        if (novaSenha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "A nova senha ultrapassa o limite de 72 bytes");
        }

        if (!novaSenha.equals(confirmarSenha)) {
            throw new IllegalArgumentException(
                    "As novas senhas não coincidem");
        }

        if (passwordEncoder.matches(
                novaSenha, usuario.getSenhaHash())) {

            throw new IllegalArgumentException(
                    "A nova senha deve ser diferente da atual");
        }

        usuario.alterarSenha(passwordEncoder.encode(novaSenha));

        usuarioRepository.save(usuario);
    }
}