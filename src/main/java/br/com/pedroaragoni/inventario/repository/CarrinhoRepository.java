package br.com.pedroaragoni.inventario.repository;

import br.com.pedroaragoni.inventario.model.Carrinho;
import br.com.pedroaragoni.inventario.model.Escola;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CarrinhoRepository
        extends JpaRepository<Carrinho, Long> {

    // Lista todos os carrinhos da escola em ordem alfabética.
    List<Carrinho> findByEscolaOrderByNomeAsc(
            Escola escola);

    // Lista somente os carrinhos ativos da escola.
    List<Carrinho> findByEscolaAndAtivoTrueOrderByNomeAsc(
            Escola escola);

    // Busca um carrinho pertencente à escola.
    Optional<Carrinho> findByIdAndEscola(
            Long id,
            Escola escola);

    // Verifica nomes duplicados durante o cadastro.
    boolean existsByNomeIgnoreCaseAndEscola(
            String nome,
            Escola escola);

    // Verifica nomes duplicados durante a edição.
    boolean existsByNomeIgnoreCaseAndEscolaAndIdNot(
            String nome,
            Escola escola,
            Long id);

    // Lista os carrinhos ativos de determinada localização.
    List<Carrinho> findByEscolaAndLocalizacao_IdAndAtivoTrueOrderByNomeAsc(
            Escola escola,
            Long localizacaoId);

    // Verifica se uma localização possui carrinhos ativos.
    boolean existsByEscolaAndLocalizacao_IdAndAtivoTrue(
            Escola escola,
            Long localizacaoId);
}