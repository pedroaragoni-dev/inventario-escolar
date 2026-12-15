package br.com.pedroaragoni.inventario.service;

import br.com.pedroaragoni.inventario.model.Categoria;
import br.com.pedroaragoni.inventario.model.Escola;
import br.com.pedroaragoni.inventario.repository.CategoriaRepository;
import br.com.pedroaragoni.inventario.exception.CategoriaJaCadastradaException;
import br.com.pedroaragoni.inventario.exception.CategoriaNaoEncontradaException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final EscolaService escolaService;

    public CategoriaService(
            CategoriaRepository categoriaRepository,
            EscolaService escolaService) {

        this.categoriaRepository = categoriaRepository;
        this.escolaService = escolaService;
    }

    // Lista somente as categorias da escola atual.
    public List<Categoria> listarTodas() {
        return categoriaRepository.findByEscola(
                escolaService.obterEscolaAtual());
    }

    public List<Categoria> listarAtivas() {
        return categoriaRepository.findByEscolaAndAtivoTrue(
                escolaService.obterEscolaAtual());
    }

    // Impede o acesso a categorias de outras escolas.
    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findByIdAndEscola(
                        id, escolaService.obterEscolaAtual())
                .orElseThrow(() -> new CategoriaNaoEncontradaException(id));
    }

    public Categoria cadastrar(String nome) {

        Escola escola = escolaService.obterEscolaAtual();

        if (categoriaRepository.existsByNomeAndEscola(nome, escola)) {
            throw new CategoriaJaCadastradaException();
        }

        Categoria categoria = new Categoria(nome, escola);

        return categoriaRepository.save(categoria);
    }

    public Categoria alterarNome(Long id, String nome) {

        Categoria categoria = buscarPorId(id);

        if (categoriaRepository.existsByNomeAndEscolaAndIdNot(
                nome, categoria.getEscola(), id)) {

            throw new CategoriaJaCadastradaException();
        }

        categoria.alterarNome(nome);

        return categoriaRepository.save(categoria);
    }

    public Categoria inativar(Long id) {
        Categoria categoria = buscarPorId(id);
        categoria.inativar();
        return categoriaRepository.save(categoria);
    }

    public Categoria reativar(Long id) {
        Categoria categoria = buscarPorId(id);
        categoria.reativar();
        return categoriaRepository.save(categoria);
    }
}