package br.com.pedroaragoni.inventario.service;

import br.com.pedroaragoni.inventario.model.Localizacao;
import br.com.pedroaragoni.inventario.model.Escola;
import br.com.pedroaragoni.inventario.repository.LocalizacaoRepository;
import br.com.pedroaragoni.inventario.exception.LocalizacaoJaCadastradaException;
import br.com.pedroaragoni.inventario.exception.LocalizacaoNaoEncontradaException;
import org.springframework.stereotype.Service;
import br.com.pedroaragoni.inventario.repository.CarrinhoRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LocalizacaoService {

    private final LocalizacaoRepository localizacaoRepository;
    private final EscolaService escolaService;
    private final CarrinhoRepository carrinhoRepository;

    public LocalizacaoService(
            LocalizacaoRepository localizacaoRepository,
            EscolaService escolaService,
            CarrinhoRepository carrinhoRepository) {

        this.localizacaoRepository = localizacaoRepository;
        this.escolaService = escolaService;
        this.carrinhoRepository = carrinhoRepository;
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

    // Impede a inativação de locais com carrinhos ativos.
    @Transactional
    public Localizacao inativar(Long id) {

        Localizacao localizacao = buscarPorId(id);

        boolean possuiCarrinhosAtivos = carrinhoRepository
                .existsByEscolaAndLocalizacao_IdAndAtivoTrue(
                        escolaService.obterEscolaAtual(),
                        id
                );

        if (possuiCarrinhosAtivos) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Não é possível inativar esta localização, "
                            + "pois existem carrinhos ativos nela. "
                            + "Transfira ou inative os carrinhos primeiro."
            );
        }

        localizacao.inativar();

        return localizacaoRepository.save(localizacao);
    }

    public Localizacao reativar(Long id) {
        Localizacao localizacao = buscarPorId(id);
        localizacao.reativar();
        return localizacaoRepository.save(localizacao);
    }
}