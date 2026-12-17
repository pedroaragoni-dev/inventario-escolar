package br.com.pedroaragoni.inventario.service;

import br.com.pedroaragoni.inventario.model.PerfilUsuario;
import br.com.pedroaragoni.inventario.model.Usuario;
import br.com.pedroaragoni.inventario.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PerfilService perfilService;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PerfilService perfilService) {

        this.usuarioRepository = usuarioRepository;
        this.perfilService = perfilService;
    }

    // Verifica se o usuário conectado é administrador.
    public Usuario obterAdministradorAtual() {

        Usuario usuario = perfilService.obterUsuarioAtual();

        if (usuario.getPerfil() != PerfilUsuario.ADMINISTRADOR) {
            throw new AccessDeniedException(
                    "Acesso permitido somente para administradores");
        }

        return usuario;
    }

    // Lista somente os usuários da escola do administrador.
    public List<UsuarioResumo> listarUsuariosDaEscola() {

        Usuario administrador = obterAdministradorAtual();

        Long escolaId = administrador.getEscola().getId();

        return usuarioRepository
                .findByEscola_IdOrderByNomeAsc(escolaId)
                .stream()
                .map(usuario -> new UsuarioResumo(
                        usuario.getId(),
                        usuario.getNome(),
                        usuario.getEmail(),
                        usuario.getPerfil() == PerfilUsuario.ADMINISTRADOR
                                ? "Administrador"
                                : "Funcionário",
                        usuario.isAtivo(),
                        usuario.getId().equals(administrador.getId())
                ))
                .toList();
    }

    // Busca um funcionário pertencente à escola do administrador.
    private Usuario buscarFuncionario(Long id) {

        Usuario administrador = obterAdministradorAtual();

        Usuario funcionario = usuarioRepository
                .findByIdAndEscola_Id(
                        id, administrador.getEscola().getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Funcionário não encontrado"));

        if (funcionario.getId().equals(administrador.getId())) {
            throw new IllegalArgumentException(
                    "Você não pode alterar a situação da própria conta");
        }

        if (funcionario.getPerfil() != PerfilUsuario.FUNCIONARIO) {
            throw new IllegalArgumentException(
                    "Não é permitido alterar outro administrador");
        }

        return funcionario;
    }

    // Inativa um funcionário.
    @Transactional
    public void inativarFuncionario(Long id) {

        Usuario funcionario = buscarFuncionario(id);

        if (!funcionario.isAtivo()) {
            throw new IllegalArgumentException(
                    "Este funcionário já está inativo");
        }

        funcionario.inativar();

        usuarioRepository.save(funcionario);
    }

    // Reativa um funcionário.
    @Transactional
    public void reativarFuncionario(Long id) {

        Usuario funcionario = buscarFuncionario(id);

        if (funcionario.isAtivo()) {
            throw new IllegalArgumentException(
                    "Este funcionário já está ativo");
        }

        funcionario.reativar();

        usuarioRepository.save(funcionario);
    }

    // Disponibiliza apenas os dados necessários para a listagem.
    public record UsuarioResumo(
            Long id,
            String nome,
            String email,
            String perfil,
            boolean ativo,
            boolean propriaConta
    ) {
    }
}