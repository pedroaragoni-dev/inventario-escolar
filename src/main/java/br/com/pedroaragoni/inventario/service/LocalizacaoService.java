package br.com.pedroaragoni.inventario.service;

import br.com.pedroaragoni.inventario.model.Localizacao;
import br.com.pedroaragoni.inventario.model.Escola;
import br.com.pedroaragoni.inventario.repository.LocalizacaoRepository;
import br.com.pedroaragoni.inventario.exception.LocalizacaoJaCadastradaException;
import br.com.pedroaragoni.inventario.exception.LocalizacaoNaoEncontradaException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LocalizacaoService {

    private final LocalizacaoRepository localizacaoRepository;
    private final EscolaService escolaService;

    public LocalizacaoService(
            LocalizacaoRepository localizacaoRepository,
            EscolaService escolaService) {

        this.localizacaoRepository = localizacaoRepository;
        this.escolaService = escolaService;
    }

    // Lista todas as localizações da escola atual.
    public List<Localizacao> listarTodas() {
        return localizacaoRepository.findByEscola(
                escolaService.obterEscolaAtual());
    }

    // Lista somente as localizações ativas.
    public List<Localizacao> listarAtivas() {
        return localizacaoRepository.findByEscolaAndAtivoTrue(
                escolaService.obterEscolaAtual());
    }

    // Restringe a busca à escola atual.
    public Localizacao buscarPorId(Long id) {
        return localizacaoRepository.findByIdAndEscola(
                        id, escolaService.obterEscolaAtual())
                .orElseThrow(() ->
                        new LocalizacaoNaoEncontradaException(id));
    }

    public Localizacao cadastrar(
            String codigo,
            String nome,
            String descricao) {

        Escola escola = escolaService.obterEscolaAtual();

        // Verifica se o código já existe nesta escola.
        if (localizacaoRepository.existsByCodigoAndEscola(
                codigo, escola)) {

            throw new LocalizacaoJaCadastradaException();
        }

        Localizacao localizacao = new Localizacao(
                codigo,
                nome,
                descricao,
                escola
        );

        return localizacaoRepository.save(localizacao);
    }

    public Localizacao alterarDados(
            Long id,
            String nome,
            String descricao) {

        Localizacao localizacao = buscarPorId(id);

        localizacao.alterarDados(nome, descricao);

        return localizacaoRepository.save(localizacao);
    }

    public Localizacao inativar(Long id) {
        Localizacao localizacao = buscarPorId(id);
        localizacao.inativar();
        return localizacaoRepository.save(localizacao);
    }

    public Localizacao reativar(Long id) {
        Localizacao localizacao = buscarPorId(id);
        localizacao.reativar();
        return localizacaoRepository.save(localizacao);
    }
}