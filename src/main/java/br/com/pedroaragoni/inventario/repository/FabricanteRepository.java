package br.com.pedroaragoni.inventario.repository;

import br.com.pedroaragoni.inventario.model.Fabricante;
import br.com.pedroaragoni.inventario.model.Escola;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FabricanteRepository
        extends JpaRepository<Fabricante, Long> {

    List<Fabricante> findByEscola(Escola escola);

    List<Fabricante> findByEscolaAndAtivoTrue(Escola escola);

    Optional<Fabricante> findByIdAndEscola(Long id, Escola escola);

    boolean existsByNomeAndEscola(String nome, Escola escola);

    boolean existsByNomeAndEscolaAndIdNot(
            String nome, Escola escola, Long id);
}