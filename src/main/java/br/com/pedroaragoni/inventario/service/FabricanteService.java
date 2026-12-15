package br.com.pedroaragoni.inventario.service;

import br.com.pedroaragoni.inventario.model.Fabricante;
import br.com.pedroaragoni.inventario.model.Escola;
import br.com.pedroaragoni.inventario.repository.FabricanteRepository;
import br.com.pedroaragoni.inventario.exception.FabricanteJaCadastradoException;
import br.com.pedroaragoni.inventario.exception.FabricanteNaoEncontradoException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FabricanteService {

    private final FabricanteRepository fabricanteRepository;
    private final EscolaService escolaService;

    public FabricanteService(
            FabricanteRepository fabricanteRepository,
            EscolaService escolaService) {

        this.fabricanteRepository = fabricanteRepository;
        this.escolaService = escolaService;
    }

    // Lista somente os fabricantes da escola atual.
    public List<Fabricante> listarTodos() {
        return fabricanteRepository.findByEscola(
                escolaService.obterEscolaAtual());
    }

    public List<Fabricante> listarAtivos() {
        return fabricanteRepository.findByEscolaAndAtivoTrue(
                escolaService.obterEscolaAtual());
    }

    // Impede o acesso a fabricantes de outras escolas.
    public Fabricante buscarPorId(Long id) {
        return fabricanteRepository.findByIdAndEscola(
                        id, escolaService.obterEscolaAtual())
                .orElseThrow(() -> new FabricanteNaoEncontradoException(id));
    }

    public Fabricante cadastrar(String nome) {

        Escola escola = escolaService.obterEscolaAtual();

        if (fabricanteRepository.existsByNomeAndEscola(nome, escola)) {
            throw new FabricanteJaCadastradoException();
        }

        Fabricante fabricante = new Fabricante(nome, escola);

        return fabricanteRepository.save(fabricante);
    }

    public Fabricante alterarNome(Long id, String nome) {

        Fabricante fabricante = buscarPorId(id);

        if (fabricanteRepository.existsByNomeAndEscolaAndIdNot(
                nome, fabricante.getEscola(), id)) {

            throw new FabricanteJaCadastradoException();
        }

        fabricante.alterarNome(nome);

        return fabricanteRepository.save(fabricante);
    }

    public Fabricante inativar(Long id) {
        Fabricante fabricante = buscarPorId(id);
        fabricante.inativar();
        return fabricanteRepository.save(fabricante);
    }

    public Fabricante reativar(Long id) {
        Fabricante fabricante = buscarPorId(id);
        fabricante.reativar();
        return fabricanteRepository.save(fabricante);
    }
}