package br.com.pedroaragoni.inventario.repository;

import br.com.pedroaragoni.inventario.model.Localizacao;
import br.com.pedroaragoni.inventario.model.Escola;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LocalizacaoRepository
        extends JpaRepository<Localizacao, Long> {

    List<Localizacao> findByEscola(Escola escola);

    List<Localizacao> findByEscolaAndAtivoTrue(Escola escola);

    Optional<Localizacao> findByIdAndEscola(
            Long id, Escola escola);

    boolean existsByCodigoAndEscola(
            String codigo, Escola escola);
}