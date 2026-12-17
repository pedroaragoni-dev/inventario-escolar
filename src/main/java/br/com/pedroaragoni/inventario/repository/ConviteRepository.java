package br.com.pedroaragoni.inventario.repository;

import br.com.pedroaragoni.inventario.model.Convite;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface ConviteRepository
        extends JpaRepository<Convite, Long> {

    // Lista os convites da escola, dos mais recentes aos antigos.
    List<Convite> findByEscola_IdOrderByDataCriacaoDesc(
            Long escolaId);

    // Busca um convite pelo identificador protegido.
    Optional<Convite> findByTokenHash(String tokenHash);

    // Bloqueia o registro durante a utilização do convite.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Convite> findOneByTokenHash(String tokenHash);

    // Busca e bloqueia um convite da própria escola
    // durante o cancelamento.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Convite> findByIdAndEscola_Id(
            Long id, Long escolaId);

    // Busca convites anteriores para o mesmo e-mail.
    List<Convite> findByEscola_IdAndEmailIgnoreCase(
            Long escolaId, String email);
}