package br.com.pedroaragoni.inventario.service;

import br.com.pedroaragoni.inventario.model.Carrinho;
import br.com.pedroaragoni.inventario.model.Escola;
import br.com.pedroaragoni.inventario.model.Localizacao;
import br.com.pedroaragoni.inventario.repository.CarrinhoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CarrinhoService {

    private final CarrinhoRepository carrinhoRepository;
    private final EscolaService escolaService;
    private final LocalizacaoService localizacaoService;

    public CarrinhoService(
            CarrinhoRepository carrinhoRepository,
            EscolaService escolaService,
            LocalizacaoService localizacaoService) {

        this.carrinhoRepository = carrinhoRepository;
        this.escolaService = escolaService;
        this.localizacaoService = localizacaoService;
    }

    // Lista todos os carrinhos da escola.
    @Transactional(readOnly = true)
    public List<Carrinho> listarTodos() {

        return carrinhoRepository.findByEscolaOrderByNomeAsc(
                escolaService.obterEscolaAtual());
    }

    // Lista somente os carrinhos ativos.
    @Transactional(readOnly = true)
    public List<Carrinho> listarAtivos() {

        return carrinhoRepository
                .findByEscolaAndAtivoTrueOrderByNomeAsc(
                        escolaService.obterEscolaAtual());
    }

    // Busca um carrinho da escola atual.
    @Transactional(readOnly = true)
    public Carrinho buscarPorId(Long id) {

        return carrinhoRepository.findByIdAndEscola(
                        id,
                        escolaService.obterEscolaAtual())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Carrinho não encontrado"));
    }

    // Cadastra um novo carrinho.
    public Carrinho cadastrar(
            String nome,
            Long localizacaoId,
            int capacidadeEquipamentos,
            int quantidadeCarregadores,
            String observacoes) {

        Escola escola = escolaService.obterEscolaAtual();

        validarDados(
                nome,
                capacidadeEquipamentos,
                quantidadeCarregadores);

        nome = nome.strip();

        if (carrinhoRepository.existsByNomeIgnoreCaseAndEscola(
                nome, escola)) {

            throw new IllegalArgumentException(
                    "Já existe um carrinho com esse nome");
        }

        Localizacao localizacao =
                buscarLocalizacaoAtiva(localizacaoId);

        Carrinho carrinho = new Carrinho(
                nome,
                localizacao,
                capacidadeEquipamentos,
                quantidadeCarregadores,
                normalizarObservacoes(observacoes),
                escola
        );

        return carrinhoRepository.save(carrinho);
    }

    // Edita os dados do carrinho.
    public Carrinho alterarDados(
            Long id,
            String nome,
            int capacidadeEquipamentos,
            int quantidadeCarregadores,
            String observacoes) {

        Carrinho carrinho = buscarPorId(id);

        validarDados(
                nome,
                capacidadeEquipamentos,
                quantidadeCarregadores);

        nome = nome.strip();

        if (carrinhoRepository
                .existsByNomeIgnoreCaseAndEscolaAndIdNot(
                        nome, carrinho.getEscola(), id)) {

            throw new IllegalArgumentException(
                    "Já existe um carrinho com esse nome");
        }

        carrinho.atualizarDados(
                nome,
                capacidadeEquipamentos,
                quantidadeCarregadores,
                normalizarObservacoes(observacoes)
        );

        return carrinhoRepository.save(carrinho);
    }

    // Transfere o carrinho para outra sala.
    public Carrinho alterarLocalizacao(
            Long id,
            Long localizacaoId) {

        Carrinho carrinho = buscarPorId(id);

        Localizacao destino =
                buscarLocalizacaoAtiva(localizacaoId);

        if (carrinho.getLocalizacao().getId()
                .equals(destino.getId())) {

            throw new IllegalArgumentException(
                    "O carrinho já está nessa localização");
        }

        carrinho.alterarLocalizacao(destino);

        return carrinhoRepository.save(carrinho);
    }

    // Inativa o carrinho sem excluir o cadastro.
    public Carrinho inativar(Long id) {

        Carrinho carrinho = buscarPorId(id);

        if (!carrinho.isAtivo()) {
            throw new IllegalStateException(
                    "O carrinho já está inativo");
        }

        carrinho.inativar();

        return carrinhoRepository.save(carrinho);
    }

    // Reativa um carrinho anteriormente inativado.
    public Carrinho reativar(Long id) {

        Carrinho carrinho = buscarPorId(id);

        if (carrinho.isAtivo()) {
            throw new IllegalStateException(
                    "O carrinho já está ativo");
        }

        if (!carrinho.getLocalizacao().isAtivo()) {
            throw new IllegalStateException(
                    "Transfira o carrinho para uma localização "
                            + "ativa antes de reativá-lo");
        }

        carrinho.reativar();

        return carrinhoRepository.save(carrinho);
    }

    // Valida a localização informada.
    private Localizacao buscarLocalizacaoAtiva(
            Long localizacaoId) {

        if (localizacaoId == null) {
            throw new IllegalArgumentException(
                    "Selecione uma localização");
        }

        Localizacao localizacao =
                localizacaoService.buscarPorId(localizacaoId);

        if (!localizacao.isAtivo()) {
            throw new IllegalArgumentException(
                    "A localização selecionada está inativa");
        }

        return localizacao;
    }

    // Valida os dados de cadastro e edição.
    private void validarDados(
            String nome,
            int capacidadeEquipamentos,
            int quantidadeCarregadores) {

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome do carrinho é obrigatório");
        }

        if (nome.strip().length() > 100) {
            throw new IllegalArgumentException(
                    "O nome deve possuir no máximo 100 caracteres");
        }

        if (capacidadeEquipamentos <= 0) {
            throw new IllegalArgumentException(
                    "A capacidade deve ser maior que zero");
        }

        if (quantidadeCarregadores < 0) {
            throw new IllegalArgumentException(
                    "A quantidade de carregadores não pode ser negativa");
        }
    }

    // Remove espaços desnecessários das observações.
    private String normalizarObservacoes(String observacoes) {

        if (observacoes == null || observacoes.isBlank()) {
            return null;
        }

        return observacoes.strip();
    }
}