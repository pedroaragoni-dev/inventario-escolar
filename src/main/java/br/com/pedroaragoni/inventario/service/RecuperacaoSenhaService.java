package br.com.pedroaragoni.inventario.service;

import br.com.pedroaragoni.inventario.model.RecuperacaoSenha;
import br.com.pedroaragoni.inventario.model.Usuario;
import br.com.pedroaragoni.inventario.repository.RecuperacaoSenhaRepository;
import br.com.pedroaragoni.inventario.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class RecuperacaoSenhaService {

    private final RecuperacaoSenhaRepository recuperacaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.url-base}")
    private String urlBase;

    public RecuperacaoSenhaService(
            RecuperacaoSenhaRepository recuperacaoRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService) {

        this.recuperacaoRepository = recuperacaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    // Solicita a recuperação de senha.
    @Transactional
    public void solicitarRecuperacao(String email) {

        if (email == null || email.isBlank()
                || email.length() > 254) {
            return;
        }

        Usuario usuario = usuarioRepository
                .findOneByEmailIgnoreCase(email.trim())
                .orElse(null);

        if (usuario == null
                || !usuario.isAtivo()
                || !usuario.getEscola().isAtivo()) {
            return;
        }

        // Limita a três solicitações por hora.
        Instant umaHoraAtras = Instant.now()
                .minus(1, ChronoUnit.HOURS);

        long quantidade = recuperacaoRepository
                .countByUsuario_IdAndDataCriacaoAfter(
                        usuario.getId(), umaHoraAtras);

        if (quantidade >= 3) {
            return;
        }

        // Cancela os links anteriores.
        cancelarPendentes(usuario.getId());

        String token = gerarToken();

        RecuperacaoSenha recuperacao = new RecuperacaoSenha(
                usuario,
                calcularHash(token)
        );

        recuperacaoRepository.save(recuperacao);

        String link = urlBase
                + "/redefinir-senha?token=" + token;

        emailService.enviarRecuperacaoSenha(
                usuario.getEmail(),
                usuario.getNome(),
                link
        );
    }

    // Verifica se o link pode ser utilizado.
    @Transactional(readOnly = true)
    public boolean tokenValido(String token) {

        if (token == null || token.isBlank()) {
            return false;
        }

        return recuperacaoRepository
                .findByTokenHash(calcularHash(token))
                .filter(RecuperacaoSenha::isPendente)
                .filter(r -> r.getUsuario().isAtivo())
                .filter(r -> r.getUsuario()
                        .getEscola().isAtivo())
                .isPresent();
    }

    // Redefine a senha através do link recebido.
    @Transactional
    public void redefinirSenha(String token,
                               String novaSenha,
                               String confirmarSenha) {

        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException(
                    "Link inválido ou expirado");
        }

        String hash = calcularHash(token);

        Long usuarioId = recuperacaoRepository
                .buscarUsuarioIdPorTokenHash(hash)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Link inválido ou expirado"));

        Usuario usuario = usuarioRepository
                .findOneById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Link inválido ou expirado"));

        RecuperacaoSenha recuperacao = recuperacaoRepository
                .findOneByTokenHash(hash)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Link inválido ou expirado"));

        if (!recuperacao.isPendente()
                || !usuario.isAtivo()
                || !usuario.getEscola().isAtivo()) {

            throw new IllegalArgumentException(
                    "Link inválido ou expirado");
        }

        if (novaSenha == null || novaSenha.isBlank()
                || novaSenha.length() < 12) {

            throw new IllegalArgumentException(
                    "A senha deve possuir pelo menos 12 caracteres");
        }

        if (novaSenha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "A senha ultrapassa o limite de 72 bytes");
        }

        if (!novaSenha.equals(confirmarSenha)) {
            throw new IllegalArgumentException(
                    "As senhas não coincidem");
        }

        if (passwordEncoder.matches(
                novaSenha, usuario.getSenhaHash())) {

            throw new IllegalArgumentException(
                    "A nova senha deve ser diferente da anterior");
        }

        usuario.alterarSenha(
                passwordEncoder.encode(novaSenha));

        recuperacao.marcarComoUtilizada();

        usuarioRepository.save(usuario);
        recuperacaoRepository.save(recuperacao);

        cancelarPendentes(usuario.getId());
    }

    // Cancela solicitações anteriores ainda disponíveis.
    private void cancelarPendentes(Long usuarioId) {

        recuperacaoRepository
                .findByUsuario_IdAndDataUtilizacaoIsNullAndDataCancelamentoIsNull(
                        usuarioId)
                .forEach(RecuperacaoSenha::cancelar);
    }

    // Gera um código aleatório de 256 bits.
    private String gerarToken() {

        byte[] bytes = new byte[32];

        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    // Protege o identificador armazenado no banco.
    private String calcularHash(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException erro) {

            throw new IllegalStateException(
                    "Erro ao gerar identificador de recuperação",
                    erro);
        }
    }
}