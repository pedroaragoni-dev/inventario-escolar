package br.com.pedroaragoni.inventario.security;

import br.com.pedroaragoni.inventario.model.Escola;
import br.com.pedroaragoni.inventario.model.PerfilUsuario;
import br.com.pedroaragoni.inventario.model.Usuario;
import br.com.pedroaragoni.inventario.repository.EscolaRepository;
import br.com.pedroaragoni.inventario.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.Console;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

@Component
@Profile("criar-admin")
public class AdministradorInicial implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final EscolaRepository escolaRepository;
    private final PasswordEncoder passwordEncoder;

    public AdministradorInicial(
            UsuarioRepository usuarioRepository,
            EscolaRepository escolaRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.escolaRepository = escolaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (usuarioRepository.count() > 0) {
            System.out.println("Já existem usuários cadastrados.");
            return;
        }

        Escola escola = escolaRepository.findByCodigo("DORIVAL")
                .filter(Escola::isAtivo)
                .orElseThrow(() -> new IllegalStateException(
                        "Escola Dorival não encontrada ou inativa"));

        Console console = System.console();

        if (console == null || !console.isTerminal()) {
            throw new IllegalStateException(
                    "Execute pelo terminal do Windows.");
        }

        String email = console.readLine("Digite seu e-mail: ");

        if (email == null || email.trim().length() > 254
                || !email.trim().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            System.out.println("E-mail inválido.");
            return;
        }

        char[] senha = console.readPassword("Digite sua senha: ");
        char[] confirmacao = console.readPassword("Confirme sua senha: ");

        try {
            if (senha == null || senha.length < 12
                    || new String(senha).getBytes(
                    StandardCharsets.UTF_8).length > 72) {
                System.out.println(
                        "Use no mínimo 12 caracteres e até 72 bytes.");
                return;
            }

            if (!Arrays.equals(senha, confirmacao)) {
                System.out.println("As senhas não coincidem.");
                return;
            }

            Usuario administrador = new Usuario(
                    escola,
                    "Pedro Aragoni",
                    email.trim(),
                    passwordEncoder.encode(
                            java.nio.CharBuffer.wrap(senha)),
                    PerfilUsuario.ADMINISTRADOR
            );

            usuarioRepository.save(administrador);

            System.out.println(
                    "Administrador cadastrado com sucesso!");

        } finally {
            if (senha != null) {
                Arrays.fill(senha, '\0');
            }

            if (confirmacao != null) {
                Arrays.fill(confirmacao, '\0');
            }
        }
    }
}