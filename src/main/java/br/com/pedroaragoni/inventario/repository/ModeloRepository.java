package br.com.pedroaragoni.inventario.repository;

import br.com.pedroaragoni.inventario.model.Modelo;
import br.com.pedroaragoni.inventario.model.Escola;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ModeloRepository
        extends JpaRepository<Modelo, Long> {

    List<Modelo> findByEscola(Escola escola);

    List<Modelo> findByEscolaAndAtivoTrue(Escola escola);

    Optional<Modelo> findByIdAndEscola(
            Long id, Escola escola);

    boolean existsByNomeAndFabricante_IdAndCategoria_IdAndEscola(
            String nome,
            Long fabricanteId,
            Long categoriaId,
            Escola escola);

    boolean existsByNomeAndFabricante_IdAndCategoria_IdAndEscolaAndIdNot(
            String nome,
            Long fabricanteId,
            Long categoriaId,
            Escola escola,
            Long id);
}