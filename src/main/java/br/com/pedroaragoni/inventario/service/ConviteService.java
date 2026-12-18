package br.com.pedroaragoni.inventario.service;

import br.com.pedroaragoni.inventario.model.Convite;
import br.com.pedroaragoni.inventario.model.Usuario;
import br.com.pedroaragoni.inventario.repository.ConviteRepository;
import br.com.pedroaragoni.inventario.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import br.com.pedroaragoni.inventario.model.PerfilUsuario;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class ConviteService {

    private final ConviteRepository conviteRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final EntityManager entityManager;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom = new SecureRandom();

    public ConviteService(
            ConviteRepository conviteRepository,
            UsuarioRepository usuarioRepository,
            UsuarioService usuarioService,
            EntityManager entityManager,
            PasswordEncoder passwordEncoder) {

        this.conviteRepository = conviteRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.entityManager = entityManager;
        this.passwordEncoder = passwordEncoder;
    }

    // Dados necessários para enviar o convite.
    public record ConviteGerado(
            String token,
            String email,
            String escola) {

        @Override
        public String toString() {
            return "ConviteGerado[dados protegidos]";
        }
    }

    // Gera um convite para um novo funcionário.
    @Transactional
    public ConviteGerado gerarConvite(String email) {

        Usuario administrador =
                usuarioService.obterAdministradorAtual();

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "O e-mail é obrigatório");
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        if (email.length() > 254
                || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {

            throw new IllegalArgumentException(
                    "Informe um e-mail válido");
        }

        // Evita a criação simultânea de convites duplicados.
        entityManager.lock(
                administrador.getEscola(),
                LockModeType.PESSIMISTIC_WRITE);

        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "Não foi possível convidar este e-mail");
        }

        Long escolaId = administrador.getEscola().getId();

        List<Convite> anteriores = conviteRepository
                .findByEscola_IdAndEmailIgnoreCase(
                        escolaId, email);

        boolean existePendente = anteriores.stream()
                .anyMatch(Convite::isPendente);

        if (existePendente) {
            throw new IllegalArgumentException(
                    "Já existe um convite pendente para este e-mail");
        }

        String token = gerarToken();

        Convite convite = new Convite(
                administrador,
                email,
                calcularHash(token)
        );

        conviteRepository.save(convite);

        return new ConviteGerado(
                token,
                email,
                administrador.getEscola().getNome()
        );
    }

    // Lista os convites da escola do administrador.
    @Transactional(readOnly = true)
    public List<Convite> listarConvites() {

        Usuario administrador =
                usuarioService.obterAdministradorAtual();

        return conviteRepository
                .findByEscola_IdOrderByDataCriacaoDesc(
                        administrador.getEscola().getId());
    }

    // Cancela um convite pendente.
    @Transactional
    public void cancelarConvite(Long id) {

        Usuario administrador =
                usuarioService.obterAdministradorAtual();

        Convite convite = conviteRepository
                .findByIdAndEscola_Id(
                        id,
                        administrador.getEscola().getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Convite não encontrado"));

        if (!convite.isPendente()) {
            throw new IllegalArgumentException(
                    "Este convite não pode mais ser cancelado");
        }

        convite.cancelar();

        conviteRepository.save(convite);
    }

    // Verifica se um convite ainda pode ser utilizado.
    @Transactional(readOnly = true)
    public boolean conviteValido(String token) {

        if (token == null || token.isBlank()) {
            return false;
        }

        return conviteRepository
                .findByTokenHash(calcularHash(token))
                .filter(Convite::isPendente)
                .filter(convite -> convite.getEscola().isAtivo())
                .filter(convite -> convite.getCriador().isAtivo())
                .filter(convite -> convite.getCriador().getPerfil()
                        == PerfilUsuario.ADMINISTRADOR)
                .isPresent();
    }

    // Cadastra o funcionário através de um convite.
    @Transactional
    public void aceitarConvite(String token,
                               String nome,
                               String senha,
                               String confirmarSenha) {

        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException(
                    "Convite inválido");
        }

        Convite convite = conviteRepository
                .findOneByTokenHash(calcularHash(token))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Convite inválido ou indisponível"));

        if (!convite.isPendente()) {
            throw new IllegalArgumentException(
                    "Este convite expirou, foi cancelado ou já foi utilizado");
        }

        if (!convite.getEscola().isAtivo()
                || !convite.getCriador().isAtivo()
                || convite.getCriador().getPerfil()
                != PerfilUsuario.ADMINISTRADOR) {

            throw new IllegalArgumentException(
                    "Este convite não está mais disponível");
        }

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome é obrigatório");
        }

        nome = nome.trim();

        if (nome.length() < 2 || nome.length() > 150) {
            throw new IllegalArgumentException(
                    "O nome deve possuir entre 2 e 150 caracteres");
        }

        if (senha == null || senha.isBlank()
                || senha.length() < 12) {

            throw new IllegalArgumentException(
                    "A senha deve possuir pelo menos 12 caracteres");
        }

        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "A senha ultrapassa o limite de 72 bytes");
        }

        if (!senha.equals(confirmarSenha)) {
            throw new IllegalArgumentException(
                    "As senhas não coincidem");
        }

        if (usuarioRepository.existsByEmailIgnoreCase(
                convite.getEmail())) {

            throw new IllegalArgumentException(
                    "Não foi possível concluir o cadastro");
        }

        Usuario funcionario = new Usuario(
                convite.getEscola(),
                nome,
                convite.getEmail(),
                passwordEncoder.encode(senha),
                PerfilUsuario.FUNCIONARIO
        );

        usuarioRepository.save(funcionario);

        convite.marcarComoUtilizado();

        conviteRepository.save(convite);
    }

    // Obtém os dados necessários para a tela de cadastro.
    @Transactional(readOnly = true)
    public DadosConvite obterDadosConvite(String token) {

        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException(
                    "Convite inválido");
        }

        Convite convite = conviteRepository
                .findByTokenHash(calcularHash(token))
                .filter(Convite::isPendente)
                .filter(c -> c.getEscola().isAtivo())
                .filter(c -> c.getCriador().isAtivo())
                .filter(c -> c.getCriador().getPerfil()
                        == PerfilUsuario.ADMINISTRADOR)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Convite inválido, expirado ou indisponível"));

        return new DadosConvite(
                convite.getEmail(),
                convite.getEscola().getNome()
        );
    }

    public record DadosConvite(
            String email,
            String escola
    ) {
    }

    // Gera um token aleatório de 256 bits.
    private String gerarToken() {

        byte[] bytes = new byte[32];

        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    // Calcula o hash do token para armazenamento no banco.
    private String calcularHash(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException erro) {

            throw new IllegalStateException(
                    "Erro ao gerar identificador do convite",
                    erro);
        }
    }
}