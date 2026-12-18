package br.com.pedroaragoni.inventario.repository;

import br.com.pedroaragoni.inventario.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository
        extends JpaRepository<Usuario, Long> {

    // Busca o usuário durante o login.
    Optional<Usuario> findByEmailIgnoreCase(String email);

    // Verifica se o e-mail já está cadastrado.
    boolean existsByEmailIgnoreCase(String email);

    // Lista os usuários de uma determinada escola.
    List<Usuario> findByEscola_IdOrderByNomeAsc(Long escolaId);

    // Busca um usuário dentro da própria escola.
    Optional<Usuario> findByIdAndEscola_Id(
            Long id, Long escolaId);

    // Bloqueia o registro durante a recuperação de senha.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Usuario> findOneByEmailIgnoreCase(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Usuario> findOneById(Long id);
}