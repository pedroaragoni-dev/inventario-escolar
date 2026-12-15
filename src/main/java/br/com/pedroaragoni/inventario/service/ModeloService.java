package br.com.pedroaragoni.inventario.service;

import br.com.pedroaragoni.inventario.model.Modelo;
import br.com.pedroaragoni.inventario.model.Fabricante;
import br.com.pedroaragoni.inventario.model.Categoria;
import br.com.pedroaragoni.inventario.model.Escola;
import br.com.pedroaragoni.inventario.repository.ModeloRepository;
import br.com.pedroaragoni.inventario.exception.ModeloJaCadastradoException;
import br.com.pedroaragoni.inventario.exception.ModeloNaoEncontradoException;
import br.com.pedroaragoni.inventario.exception.RegistroInativoException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ModeloService {

    private final ModeloRepository modeloRepository;
    private final FabricanteService fabricanteService;
    private final CategoriaService categoriaService;
    private final EscolaService escolaService;

    public ModeloService(
            ModeloRepository modeloRepository,
            FabricanteService fabricanteService,
            CategoriaService categoriaService,
            EscolaService escolaService) {

        this.modeloRepository = modeloRepository;
        this.fabricanteService = fabricanteService;
        this.categoriaService = categoriaService;
        this.escolaService = escolaService;
    }

    // Lista os modelos da escola atual.
    public List<Modelo> listarTodos() {
        return modeloRepository.findByEscola(
                escolaService.obterEscolaAtual());
    }

    public List<Modelo> listarAtivos() {
        return modeloRepository.findByEscolaAndAtivoTrue(
                escolaService.obterEscolaAtual());
    }

    // Restringe a busca à escola atual.
    public Modelo buscarPorId(Long id) {
        return modeloRepository.findByIdAndEscola(
                        id, escolaService.obterEscolaAtual())
                .orElseThrow(() ->
                        new ModeloNaoEncontradoException(id));
    }

    public Modelo cadastrar(
            String nome,
            Long fabricanteId,
            Long categoriaId) {

        Escola escola = escolaService.obterEscolaAtual();

        // Os serviços já restringem as buscas à escola atual.
        Fabricante fabricante =
                fabricanteService.buscarPorId(fabricanteId);

        Categoria categoria =
                categoriaService.buscarPorId(categoriaId);

        if (!fabricante.isAtivo()) {
            throw new RegistroInativoException(
                    "Não é possível cadastrar modelo com fabricante inativo");
        }

        if (!categoria.isAtivo()) {
            throw new RegistroInativoException(
                    "Não é possível cadastrar modelo com categoria inativa");
        }

        // Verifica duplicidade dentro da escola.
        if (modeloRepository
                .existsByNomeAndFabricante_IdAndCategoria_IdAndEscola(
                        nome,
                        fabricanteId,
                        categoriaId,
                        escola)) {

            throw new ModeloJaCadastradoException();
        }

        Modelo modelo = new Modelo(
                nome,
                fabricante,
                categoria,
                escola
        );

        return modeloRepository.save(modelo);
    }

    public Modelo alterarNome(Long id, String nome) {

        Modelo modelo = buscarPorId(id);

        if (modeloRepository
                .existsByNomeAndFabricante_IdAndCategoria_IdAndEscolaAndIdNot(
                        nome,
                        modelo.getFabricante().getId(),
                        modelo.getCategoria().getId(),
                        modelo.getEscola(),
                        id)) {

            throw new ModeloJaCadastradoException();
        }

        modelo.alterarNome(nome);

        return modeloRepository.save(modelo);
    }

    public Modelo inativar(Long id) {
        Modelo modelo = buscarPorId(id);
        modelo.inativar();
        return modeloRepository.save(modelo);
    }

    public Modelo reativar(Long id) {
        Modelo modelo = buscarPorId(id);
        modelo.reativar();
        return modeloRepository.save(modelo);
    }
}