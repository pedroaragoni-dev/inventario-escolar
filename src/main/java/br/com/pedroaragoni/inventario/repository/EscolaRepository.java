package br.com.pedroaragoni.inventario.repository;

import br.com.pedroaragoni.inventario.model.Escola;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EscolaRepository extends JpaRepository<Escola, Long> {

    Optional<Escola> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);
}