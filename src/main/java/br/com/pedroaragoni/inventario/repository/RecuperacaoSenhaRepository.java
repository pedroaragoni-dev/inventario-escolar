package br.com.pedroaragoni.inventario.repository;

import br.com.pedroaragoni.inventario.model.RecuperacaoSenha;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RecuperacaoSenhaRepository
        extends JpaRepository<RecuperacaoSenha, Long> {

    // Consulta uma solicitação pelo token protegido.
    Optional<RecuperacaoSenha> findByTokenHash(
            String tokenHash);

    // Bloqueia a solicitação durante a redefinição.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RecuperacaoSenha> findOneByTokenHash(
            String tokenHash);

    // Busca solicitações ainda não utilizadas ou canceladas.
    List<RecuperacaoSenha>
    findByUsuario_IdAndDataUtilizacaoIsNullAndDataCancelamentoIsNull(
            Long usuarioId);

    // Conta solicitações recentes para limitar os envios.
    long countByUsuario_IdAndDataCriacaoAfter(
            Long usuarioId,
            Instant data);

    // Consulta somente o ID do usuário antes do bloqueio.
    @Query("""
        SELECT r.usuario.id
        FROM RecuperacaoSenha r
        WHERE r.tokenHash = :hash
        """)
    Optional<Long> buscarUsuarioIdPorTokenHash(
            @Param("hash") String hash);
}