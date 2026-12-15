package br.com.pedroaragoni.inventario.repository;

import br.com.pedroaragoni.inventario.model.Categoria;
import br.com.pedroaragoni.inventario.model.Escola;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository
        extends JpaRepository<Categoria, Long> {

    List<Categoria> findByEscola(Escola escola);

    List<Categoria> findByEscolaAndAtivoTrue(Escola escola);

    Optional<Categoria> findByIdAndEscola(Long id, Escola escola);

    boolean existsByNomeAndEscola(String nome, Escola escola);

    boolean existsByNomeAndEscolaAndIdNot(
            String nome, Escola escola, Long id);
}